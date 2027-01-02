package com.loanproject.loan.api;

import com.loanproject.loan.api.dto.LoanDetailResponse;
import com.loanproject.loan.api.dto.LoanListItem;
import com.loanproject.loan.application.LoanDetailService;
import com.loanproject.loan.application.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "채권")
@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final LoanDetailService loanDetailService;

    public LoanController(LoanService loanService, LoanDetailService loanDetailService) {
        this.loanService = loanService;
        this.loanDetailService = loanDetailService;
    }

    @Operation(summary = "채권 목록 조회", description = "삭제하지 않은 계약을 최근 등록한 순서로 조회한다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/receivables/list')")
    @GetMapping
    public List<LoanListItem> list() {
        return loanService.getLoans();
    }

    @Operation(summary = "채권 상세 조회", description = "계약, 고객, 대출신청, 서류, 거래원장, 법착, 같은 고객의 다른 채권을 함께 조회한다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/receivables/list')")
    @GetMapping("/{loanId}")
    public LoanDetailResponse get(@PathVariable Long loanId) {
        return loanDetailService.getLoan(loanId);
    }
}
