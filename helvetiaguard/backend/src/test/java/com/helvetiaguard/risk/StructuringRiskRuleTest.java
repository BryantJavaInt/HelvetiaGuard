package com.helvetiaguard.risk;

import com.helvetiaguard.account.Account;
import com.helvetiaguard.customer.Customer;
import com.helvetiaguard.risk.rules.StructuringRiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class StructuringRiskRuleTest {

    private final StructuringRiskRule rule = new StructuringRiskRule();

    private FinancialTransaction buildTx(BigDecimal amount) {
        Customer customer = Customer.builder().riskProfile(Customer.RiskProfile.LOW).country("CH").build();
        Account account = Account.builder()
            .customer(customer)
            .currency(Account.Currency.CHF)
            .createdAt(LocalDateTime.now().minusDays(60))
            .build();
        return FinancialTransaction.builder()
            .account(account)
            .amount(amount)
            .currency(FinancialTransaction.Currency.CHF)
            .channel(FinancialTransaction.Channel.CASH)
            .type(FinancialTransaction.Type.OUTGOING)
            .build();
    }

    @Test
    void amountBelowLowerBound_noContribution() {
        var result = rule.evaluate(buildTx(new BigDecimal("5000")));
        assertThat(result.score()).isZero();
    }

    @Test
    void amountInStructuringWindow_returns25() {
        var result = rule.evaluate(buildTx(new BigDecimal("9500")));
        assertThat(result.score()).isEqualTo(25);
        assertThat(result.explanation()).contains("structuring");
    }

    @Test
    void amountAboveThreshold_noContribution() {
        var result = rule.evaluate(buildTx(new BigDecimal("10001")));
        assertThat(result.score()).isZero();
    }
}
