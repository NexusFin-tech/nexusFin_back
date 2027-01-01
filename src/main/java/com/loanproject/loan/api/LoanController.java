package com.loanproject.loan.api;

import com.loanproject.loan.api.dto.LoanListItem;
import com.loanproject.loan.application.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "채권")
@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @Operation(summary = "채권 목록 조회", description = "삭제하지 않은 계약을 최근 등록한 순서로 조회한다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/receivables/list')")
    @GetMapping
    public List<LoanListItem> list() {
        return loanService.getLoans();
    }
}
