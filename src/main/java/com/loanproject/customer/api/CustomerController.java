package com.loanproject.customer.api;

import com.loanproject.customer.api.dto.CustomerListItem;
import com.loanproject.customer.application.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "고객")
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(summary = "고객 목록 조회", description = "삭제하지 않은 고객을 최근 등록한 순서로 조회한다.")
    @PreAuthorize("@menuAccess.allows(authentication.name, '/receivables/customers')")
    @GetMapping
    public List<CustomerListItem> list() {
        return customerService.getCustomers();
    }
}
