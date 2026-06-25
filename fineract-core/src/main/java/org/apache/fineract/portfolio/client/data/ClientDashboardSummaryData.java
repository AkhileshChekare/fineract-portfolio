package org.apache.fineract.portfolio.client.data;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

/**
 * Immutable data object representing a high-level summary of a client for a dashboard view.
 */
@Data
public final class ClientDashboardSummaryData implements Serializable {

    private final Long clientId;
    private final String displayName;
    private final Integer activeLoansCount;
    private final BigDecimal totalSavingsBalance;

    public static ClientDashboardSummaryData instance(final Long clientId, final String displayName, final Integer activeLoansCount,
            final BigDecimal totalSavingsBalance) {
        return new ClientDashboardSummaryData(clientId, displayName, activeLoansCount, totalSavingsBalance);
    }
}
