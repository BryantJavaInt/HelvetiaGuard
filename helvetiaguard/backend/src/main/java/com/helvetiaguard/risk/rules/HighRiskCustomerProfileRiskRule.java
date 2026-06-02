package com.helvetiaguard.risk.rules;

import com.helvetiaguard.customer.Customer;
import com.helvetiaguard.risk.RiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.springframework.stereotype.Component;

@Component
public class HighRiskCustomerProfileRiskRule implements RiskRule {

    @Override
    public RiskContribution evaluate(FinancialTransaction tx) {
        Customer.RiskProfile profile = tx.getAccount().getCustomer().getRiskProfile();
        return switch (profile) {
            case HIGH -> new RiskContribution(20, "Customer is classified as HIGH risk profile");
            case MEDIUM -> new RiskContribution(5, "Customer is classified as MEDIUM risk profile");
            default -> RiskContribution.none();
        };
    }
}
