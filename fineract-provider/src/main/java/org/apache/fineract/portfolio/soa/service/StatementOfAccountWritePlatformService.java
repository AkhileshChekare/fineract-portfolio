package org.apache.fineract.portfolio.soa.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.apache.fineract.infrastructure.core.domain.FineractContext;

public interface StatementOfAccountWritePlatformService {

    void processLoanTransactionAsync(FineractContext context, Long clientId, Long loanId, LocalDate transactionDate, String transactionType, BigDecimal amount);

    void processSavingsTransactionAsync(FineractContext context, Long clientId, Long savingsAccountId, LocalDate transactionDate, String transactionType, BigDecimal amount);
}
