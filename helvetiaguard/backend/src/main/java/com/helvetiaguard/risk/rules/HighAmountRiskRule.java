package com.helvetiaguard.risk.rules;

import com.helvetiaguard.risk.RiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class HighAmountRiskRule implements RiskRule {

    private static final BigDecimal THRESHOLD_HIGH = new BigDecimal("50000");
    private static final BigDecimal THRESHOLD_VERY_HIGH = new BigDecimal("200000");

    @Override
    public RiskContribution evaluate(FinancialTransaction tx) {
        BigDecimal amount = tx.getAmount();
        if (amount.compareTo(THRESHOLD_VERY_HIGH) >= 0) {
            return new RiskContribution(35, "Transaction amount " + amount + " exceeds 200,000 (very high value)");
        }
        if (amount.compareTo(THRESHOLD_HIGH) >= 0) {
            return new RiskContribution(20, "Transaction amount " + amount + " exceeds 50,000 (high value)");
        }
        return RiskContribution.none();
    }
}
