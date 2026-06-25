package org.apache.fineract.portfolio.soa.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.fineract.infrastructure.core.domain.AbstractPersistableCustom;
import org.apache.fineract.infrastructure.core.service.DateUtils;

@Entity
@Table(name = "m_statement_of_account")
@Getter
@Setter
@NoArgsConstructor
@Accessors(chain = true)
public class StatementOfAccount extends AbstractPersistableCustom {

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(name = "loan_id")
    private Long loanId;

    @Column(name = "savings_account_id")
    private Long savingsAccountId;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "transaction_type", length = 100, nullable = false)
    private String transactionType;

    @Column(name = "amount", scale = 6, precision = 19, nullable = false)
    private BigDecimal amount;

    @Column(name = "running_balance", scale = 6, precision = 19, nullable = false)
    private BigDecimal runningBalance;

    @Column(name = "created_on_utc", nullable = false)
    private OffsetDateTime createdOnUtc;

    public StatementOfAccount(Long clientId, Long loanId, Long savingsAccountId, LocalDate transactionDate, String transactionType, BigDecimal amount, BigDecimal runningBalance) {
        this.clientId = clientId;
        this.loanId = loanId;
        this.savingsAccountId = savingsAccountId;
        this.transactionDate = transactionDate;
        this.transactionType = transactionType;
        this.amount = amount;
        this.runningBalance = runningBalance;
        this.createdOnUtc = DateUtils.getAuditOffsetDateTime();
    }
}
