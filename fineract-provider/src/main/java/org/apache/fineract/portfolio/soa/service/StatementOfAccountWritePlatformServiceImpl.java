package org.apache.fineract.portfolio.soa.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.fineract.infrastructure.core.domain.FineractContext;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.portfolio.soa.domain.StatementOfAccount;
import org.apache.fineract.portfolio.soa.domain.StatementOfAccountRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatementOfAccountWritePlatformServiceImpl implements StatementOfAccountWritePlatformService {

    private final StatementOfAccountRepository statementOfAccountRepository;

    @Async
    @Override
    public void processLoanTransactionAsync(FineractContext context, Long clientId, Long loanId, LocalDate transactionDate, String transactionType, BigDecimal amount) {
        ThreadLocalContextUtil.init(context);
        try {
            log.debug("Async SOA processing for Loan Transaction. LoanId: {}, Type: {}", loanId, transactionType);
            
            // Fetch previous running balance
            StatementOfAccount lastRecord = statementOfAccountRepository.findFirstByLoanIdOrderByTransactionDateDescCreatedOnUtcDesc(loanId);
            BigDecimal previousBalance = lastRecord != null ? lastRecord.getRunningBalance() : BigDecimal.ZERO;
            
            // Example running balance logic (simplified: subtracts repayments, adds charges)
            // In reality, this depends heavily on the transaction type mapping. For simplicity we subtract amount if it's a repayment.
            BigDecimal newBalance = previousBalance;
            if ("REPAYMENT".equalsIgnoreCase(transactionType)) {
                newBalance = previousBalance.subtract(amount);
            } else if ("DISBURSEMENT".equalsIgnoreCase(transactionType) || "CHARGE".equalsIgnoreCase(transactionType)) {
                newBalance = previousBalance.add(amount);
            }

            StatementOfAccount soa = new StatementOfAccount(clientId, loanId, null, transactionDate, transactionType, amount, newBalance);
            statementOfAccountRepository.save(soa);
        } finally {
            ThreadLocalContextUtil.clearTenant();
        }
    }

    @Async
    @Override
    public void processSavingsTransactionAsync(FineractContext context, Long clientId, Long savingsAccountId, LocalDate transactionDate, String transactionType, BigDecimal amount) {
        ThreadLocalContextUtil.init(context);
        try {
            log.debug("Async SOA processing for Savings Transaction. SavingsId: {}, Type: {}", savingsAccountId, transactionType);

            StatementOfAccount lastRecord = statementOfAccountRepository.findFirstBySavingsAccountIdOrderByTransactionDateDescCreatedOnUtcDesc(savingsAccountId);
            BigDecimal previousBalance = lastRecord != null ? lastRecord.getRunningBalance() : BigDecimal.ZERO;

            BigDecimal newBalance = previousBalance;
            if ("DEPOSIT".equalsIgnoreCase(transactionType)) {
                newBalance = previousBalance.add(amount);
            } else if ("WITHDRAWAL".equalsIgnoreCase(transactionType)) {
                newBalance = previousBalance.subtract(amount);
            }

            StatementOfAccount soa = new StatementOfAccount(clientId, null, savingsAccountId, transactionDate, transactionType, amount, newBalance);
            statementOfAccountRepository.save(soa);
        } finally {
            ThreadLocalContextUtil.clearTenant();
        }
    }
}
