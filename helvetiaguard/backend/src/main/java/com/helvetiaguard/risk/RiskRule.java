package com.helvetiaguard.risk;

import com.helvetiaguard.transaction.FinancialTransaction;

public interface RiskRule {
    RiskContribution evaluate(FinancialTransaction transaction);

    record RiskContribution(int score, String explanation) {
        public static RiskContribution none() {
            return new RiskContribution(0, null);
        }

        public boolean hasContribution() {
            return score > 0;
        }
    }
}
