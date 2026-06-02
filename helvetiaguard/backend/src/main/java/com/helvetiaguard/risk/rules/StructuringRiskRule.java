package com.helvetiaguard.risk.rules;

import com.helvetiaguard.risk.RiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Detects structuring (smurfing): amounts just below standard reporting thresholds
 * to deliberately avoid regulatory detection.
 */
@Component
public class StructuringRiskRule implements RiskRule {

    // Common FINMA / EU reporting threshold
    private static final BigDecimal REPORTING_THRESHOLD = new BigDecimal("10000");
    // Window below threshold considered suspicious (e.g. 9000–9999)
    private static final BigDecimal LOWER_BOUND = new BigDecimal("9000");

    @Override
    public RiskContribution evaluate(FinancialTransaction tx) {
        BigDecimal amount = tx.getAmount();
        if (amount.compareTo(LOWER_BOUND) >= 0 && amount.compareTo(REPORTING_THRESHOLD) < 0) {
            return new RiskContribution(25, "Amount " + amount
                + " is just below the reporting threshold of " + REPORTING_THRESHOLD
                + " – possible structuring / smurfing");
        }
        return RiskContribution.none();
    }
}
