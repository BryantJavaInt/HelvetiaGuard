package com.helvetiaguard.risk.rules;

import com.helvetiaguard.risk.RiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class HighRiskCountryRiskRule implements RiskRule {

    // FATF and internationally recognised high-risk / non-cooperative jurisdictions
    private static final Set<String> HIGH_RISK_COUNTRIES = Set.of(
        "AF", "BY", "CF", "CG", "CD", "CU", "ER", "ET", "GN", "GW",
        "HT", "IR", "KP", "LB", "LY", "ML", "MM", "NI", "PK", "RU",
        "SO", "SS", "SD", "SY", "TZ", "VE", "YE", "ZW"
    );

    @Override
    public RiskContribution evaluate(FinancialTransaction tx) {
        String country = tx.getDestinationCountry();
        if (country != null && HIGH_RISK_COUNTRIES.contains(country.toUpperCase())) {
            return new RiskContribution(30, "Destination country " + country + " is on the high-risk jurisdiction list");
        }
        return RiskContribution.none();
    }
}
