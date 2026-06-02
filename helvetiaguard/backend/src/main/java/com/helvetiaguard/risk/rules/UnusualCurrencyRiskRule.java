package com.helvetiaguard.risk.rules;

import com.helvetiaguard.risk.RiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.springframework.stereotype.Component;

@Component
public class UnusualCurrencyRiskRule implements RiskRule {

    @Override
    public RiskContribution evaluate(FinancialTransaction tx) {
        // Account currency and transaction currency mismatch may indicate conversion layering
        String accountCurrency = tx.getAccount().getCurrency().name();
        String txCurrency = tx.getCurrency().name();
        if (!accountCurrency.equals(txCurrency)) {
            return new RiskContribution(15, "Transaction currency " + txCurrency
                + " differs from account currency " + accountCurrency + " (possible currency layering)");
        }
        return RiskContribution.none();
    }
}
