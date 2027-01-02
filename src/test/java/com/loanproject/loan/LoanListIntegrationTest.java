package com.loanproject.loan;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.loanproject.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class LoanListIntegrationTest extends IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM loan_info_trade");
        jdbcTemplate.update("DELETE FROM loan_info");
        jdbcTemplate.update("DELETE FROM cust_info");
        jdbcTemplate.update("INSERT INTO cust_info (no, name, phone) VALUES (1001, '김고객', '01000000001')");
        insertLoan(2001, 1000, null);
        insertLoan(2002, 2000, null);
        insertLoan(2003, 3000, "SYSTIMESTAMP");
    }

    @Test
    @DisplayName("채권 목록: 고객 이름을 붙여 최근 순으로 조회하고, 삭제한 계약은 제외한다")
    void list() throws Exception {
        mockMvc.perform(get("/api/loans").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].loanId").value(2002))
                .andExpect(jsonPath("$[0].balance").value(2000))
                .andExpect(jsonPath("$[0].customerName").value("김고객"))
                .andExpect(jsonPath("$[1].loanId").value(2001));
    }

    @Test
    @DisplayName("채권 상세: 거래원장을 최근 순으로 함께 조회하고, 삭제했거나 없는 계약은 404")
    void detail() throws Exception {
        jdbcTemplate.update("INSERT INTO loan_info_trade (loan_info_no, trade_seq, after_balance) VALUES (2001, 1, 5000)");
        jdbcTemplate.update("INSERT INTO loan_info_trade (loan_info_no, trade_seq, after_balance) VALUES (2001, 2, 1000)");
        mockMvc.perform(get("/api/loans/2001").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contract.loanId").value(2001))
                .andExpect(jsonPath("$.customer.name").value("김고객"))
                .andExpect(jsonPath("$.trades[0].sequence").value(2))
                .andExpect(jsonPath("$.otherLoans[0].loanId").value(2002));
        mockMvc.perform(get("/api/loans/2003").with(jwt())).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("토큰이 없으면 401")
    void listWithoutToken() throws Exception {
        mockMvc.perform(get("/api/loans")).andExpect(status().isUnauthorized());
    }

    private void insertLoan(long id, long balance, String deletedAt) {
        jdbcTemplate.update("INSERT INTO loan_info (no, cust_info_no, loan_amount, balance, status, del_time) "
                + "VALUES (?, 1001, 5000, ?, '01', " + deletedAt + ")", id, balance);
    }
}
