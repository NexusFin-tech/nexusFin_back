package com.loanproject.loan.application;

import com.loanproject.customer.application.CustomerDetail;
import com.loanproject.customer.application.CustomerService;
import com.loanproject.customer.application.CustomerSummary;
import com.loanproject.global.exception.BusinessException;
import com.loanproject.global.exception.ErrorCode;
import com.loanproject.legal.application.LegalCaseItem;
import com.loanproject.legal.application.LegalCaseService;
import com.loanproject.loan.api.dto.LoanApplicationDetail;
import com.loanproject.loan.api.dto.LoanContract;
import com.loanproject.loan.api.dto.LoanDetailResponse;
import com.loanproject.loan.api.dto.LoanDocumentItem;
import com.loanproject.loan.api.dto.LoanListItem;
import com.loanproject.loan.domain.Loan;
import com.loanproject.loan.domain.LoanApplication;
import com.loanproject.loan.domain.LoanApplicationDocument;
import com.loanproject.loan.domain.LoanApplicationDocumentRepository;
import com.loanproject.loan.domain.LoanApplicationRepository;
import com.loanproject.loan.domain.LoanRepository;
import com.loanproject.member.application.MemberService;
import com.loanproject.repayment.application.TradeItem;
import com.loanproject.repayment.application.TradeService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 채권 상세 화면에 필요한 정보를 여러 도메인에서 모은다. */
@Service
@Transactional(readOnly = true)
public class LoanDetailService {

    private final LoanRepository loanRepository;
    private final LoanApplicationRepository applicationRepository;
    private final LoanApplicationDocumentRepository documentRepository;
    private final CustomerService customerService;
    private final TradeService tradeService;
    private final LegalCaseService legalCaseService;
    private final MemberService memberService;

    public LoanDetailService(LoanRepository loanRepository, LoanApplicationRepository applicationRepository,
                             LoanApplicationDocumentRepository documentRepository, CustomerService customerService,
                             TradeService tradeService, LegalCaseService legalCaseService, MemberService memberService) {
        this.loanRepository = loanRepository;
        this.applicationRepository = applicationRepository;
        this.documentRepository = documentRepository;
        this.customerService = customerService;
        this.tradeService = tradeService;
        this.legalCaseService = legalCaseService;
        this.memberService = memberService;
    }

    public LoanDetailResponse getLoan(Long loanId) {
        Loan loan = loanRepository.findByIdAndDeletedAtIsNull(loanId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOAN_NOT_FOUND));
        LoanContract contract = LoanContract.from(loan);
        CustomerDetail customer = customerService.getCustomer(loan.getCustomerId());
        List<LoanApplicationDetail> applications = getApplications(customer.customerId());
        List<TradeItem> trades = tradeService.getTrades(loanId);
        List<LegalCaseItem> legalCases = legalCaseService.getLegalCases(loanId);

        CustomerSummary summary = new CustomerSummary(customer.customerId(), customer.name(), customer.phone());
        List<LoanListItem> otherLoans = loanRepository
                .findByCustomerIdAndDeletedAtIsNullOrderByIdDesc(loan.getCustomerId()).stream()
                .filter(other -> !other.getId().equals(loanId))
                .map(other -> LoanListItem.of(other, summary)).toList();
        return new LoanDetailResponse(contract, customer, applications, trades, legalCases, otherLoans,
                getStaffNames(contract, customer, applications, trades, legalCases));
    }

    private List<LoanApplicationDetail> getApplications(Long customerId) {
        List<LoanApplication> applications =
                applicationRepository.findByCustomerIdAndDeletedAtIsNullOrderByIdDesc(customerId);
        Map<Long, List<LoanDocumentItem>> documents = documentRepository
                .findByApplicationIdInAndDeletedAtIsNullOrderById(
                        applications.stream().map(LoanApplication::getId).toList()).stream()
                .collect(Collectors.groupingBy(LoanApplicationDocument::getApplicationId,
                        Collectors.mapping(LoanDocumentItem::from, Collectors.toList())));
        return applications.stream()
                .map(application -> LoanApplicationDetail.of(application,
                        documents.getOrDefault(application.getId(), List.of())))
                .toList();
    }

    private Map<Long, String> getStaffNames(LoanContract contract, CustomerDetail customer,
                                            List<LoanApplicationDetail> applications, List<TradeItem> trades,
                                            List<LegalCaseItem> legalCases) {
        Set<Long> staffIds = Stream.of(
                        Stream.of(contract.createdBy(), contract.updatedBy(), customer.createdBy(), customer.updatedBy()),
                        applications.stream().flatMap(application -> Stream.of(application.managerId(),
                                application.reviewerId(), application.createdBy(), application.updatedBy())),
                        trades.stream().map(TradeItem::createdBy),
                        legalCases.stream().flatMap(legal -> Stream.of(legal.createdBy(), legal.updatedBy())))
                .flatMap(ids -> ids).filter(Objects::nonNull).collect(Collectors.toSet());
        return memberService.getNames(staffIds);
    }
}
