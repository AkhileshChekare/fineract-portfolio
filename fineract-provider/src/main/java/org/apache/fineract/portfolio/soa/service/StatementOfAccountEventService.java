package org.apache.fineract.portfolio.soa.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.infrastructure.event.business.BusinessEventListener;
import org.apache.fineract.infrastructure.event.business.domain.loan.transaction.LoanTransactionMakeRepaymentPostBusinessEvent;
import org.apache.fineract.infrastructure.event.business.domain.savings.transaction.SavingsDepositBusinessEvent;
import org.apache.fineract.infrastructure.event.business.domain.savings.transaction.SavingsWithdrawalBusinessEvent;
import org.apache.fineract.infrastructure.event.business.service.BusinessEventNotifierService;
import org.apache.fineract.portfolio.loanaccount.domain.LoanTransaction;
import org.apache.fineract.portfolio.savings.domain.SavingsAccountTransaction;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatementOfAccountEventService {

    private final BusinessEventNotifierService businessEventNotifierService;
    private final StatementOfAccountWritePlatformService statementOfAccountWritePlatformService;

    @PostConstruct
    public void addListeners() {
        businessEventNotifierService.addPostBusinessEventListener(LoanTransactionMakeRepaymentPostBusinessEvent.class, new LoanRepaymentListener());
        businessEventNotifierService.addPostBusinessEventListener(SavingsDepositBusinessEvent.class, new SavingsDepositListener());
        businessEventNotifierService.addPostBusinessEventListener(SavingsWithdrawalBusinessEvent.class, new SavingsWithdrawalListener());
    }

    private final class LoanRepaymentListener implements BusinessEventListener<LoanTransactionMakeRepaymentPostBusinessEvent> {
        @Override
        public void onBusinessEvent(LoanTransactionMakeRepaymentPostBusinessEvent event) {
            LoanTransaction transaction = event.get();
            log.debug("SOA caught LoanTransactionMakeRepaymentPostBusinessEvent for transaction {}", transaction.getId());
            statementOfAccountWritePlatformService.processLoanTransactionAsync(
                ThreadLocalContextUtil.getContext(),
                transaction.getLoan().getClientId(),
                transaction.getLoan().getId(),
                transaction.getTransactionDate(),
                "REPAYMENT",
                transaction.getAmount()
            );
        }
    }

    private final class SavingsDepositListener implements BusinessEventListener<SavingsDepositBusinessEvent> {
        @Override
        public void onBusinessEvent(SavingsDepositBusinessEvent event) {
            SavingsAccountTransaction transaction = event.get();
            log.debug("SOA caught SavingsDepositBusinessEvent for transaction {}", transaction.getId());
            statementOfAccountWritePlatformService.processSavingsTransactionAsync(
                ThreadLocalContextUtil.getContext(),
                transaction.getSavingsAccount().clientId(),
                transaction.getSavingsAccount().getId(),
                transaction.getTransactionDate(),
                "DEPOSIT",
                transaction.getAmount()
            );
        }
    }

    private final class SavingsWithdrawalListener implements BusinessEventListener<SavingsWithdrawalBusinessEvent> {
        @Override
        public void onBusinessEvent(SavingsWithdrawalBusinessEvent event) {
            SavingsAccountTransaction transaction = event.get();
            log.debug("SOA caught SavingsWithdrawalBusinessEvent for transaction {}", transaction.getId());
            statementOfAccountWritePlatformService.processSavingsTransactionAsync(
                ThreadLocalContextUtil.getContext(),
                transaction.getSavingsAccount().clientId(),
                transaction.getSavingsAccount().getId(),
                transaction.getTransactionDate(),
                "WITHDRAWAL",
                transaction.getAmount()
            );
        }
    }
}
