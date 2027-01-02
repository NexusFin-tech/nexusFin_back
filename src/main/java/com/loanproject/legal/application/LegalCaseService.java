package com.loanproject.legal.application;

import com.loanproject.legal.domain.LegalCaseRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LegalCaseService {

    private final LegalCaseRepository legalCaseRepository;

    public LegalCaseService(LegalCaseRepository legalCaseRepository) {
        this.legalCaseRepository = legalCaseRepository;
    }

    public List<LegalCaseItem> getLegalCases(Long loanId) {
        return legalCaseRepository.findByLoanIdAndDeletedAtIsNullOrderByIdDesc(loanId).stream()
                .map(LegalCaseItem::from).toList();
    }
}
