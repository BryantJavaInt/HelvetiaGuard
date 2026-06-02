package com.helvetiaguard.risk.rules;

import com.helvetiaguard.risk.RiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.springframework.stereotype.Component;

@Component
public class InternationalTransactionRiskRule implements RiskRule {

    private static final String HOME_COUNTRY = "CH";

    @Override
    public RiskContribution evaluate(FinancialTransaction tx) {
        String dest = tx.getDestinationCountry();
        if (dest != null && !dest.isBlank() && !dest.equalsIgnoreCase(HOME_COUNTRY)) {
            return new RiskContribution(10, "Cross-border transfer to country: " + dest);
        }
        return RiskContribution.none();
    }
}
