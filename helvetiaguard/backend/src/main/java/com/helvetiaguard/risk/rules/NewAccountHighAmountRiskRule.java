package com.helvetiaguard.risk.rules;

import com.helvetiaguard.risk.RiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class NewAccountHighAmountRiskRule implements RiskRule {

    private static final int NEW_ACCOUNT_DAYS = 30;
    private static final BigDecimal HIGH_AMOUNT_THRESHOLD = new BigDecimal("5000");

    @Override
    public RiskContribution evaluate(FinancialTransaction tx) {
        LocalDateTime accountCreatedAt = tx.getAccount().getCreatedAt();
        boolean isNew = accountCreatedAt != null
            && accountCreatedAt.isAfter(LocalDateTime.now().minusDays(NEW_ACCOUNT_DAYS));
        boolean isHighAmount = tx.getAmount().compareTo(HIGH_AMOUNT_THRESHOLD) >= 0;

        if (isNew && isHighAmount) {
            return new RiskContribution(20, "Account is less than " + NEW_ACCOUNT_DAYS
                + " days old and transaction amount is " + tx.getAmount()
                + " (new account high-value activity)");
        }
        return RiskContribution.none();
    }
}
