package com.helvetiaguard.risk;

import com.helvetiaguard.account.Account;
import com.helvetiaguard.customer.Customer;
import com.helvetiaguard.risk.rules.HighAmountRiskRule;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class HighAmountRiskRuleTest {

    private final HighAmountRiskRule rule = new HighAmountRiskRule();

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
            .channel(FinancialTransaction.Channel.TRANSFER)
            .type(FinancialTransaction.Type.OUTGOING)
            .build();
    }

    @Test
    void belowThreshold_returnsNoContribution() {
        var result = rule.evaluate(buildTx(new BigDecimal("1000")));
        assertThat(result.score()).isZero();
    }

    @Test
    void aboveHighThreshold_returns20() {
        var result = rule.evaluate(buildTx(new BigDecimal("75000")));
        assertThat(result.score()).isEqualTo(20);
    }

    @Test
    void aboveVeryHighThreshold_returns35() {
        var result = rule.evaluate(buildTx(new BigDecimal("250000")));
        assertThat(result.score()).isEqualTo(35);
    }
}
