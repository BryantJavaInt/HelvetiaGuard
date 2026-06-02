package com.helvetiaguard.risk;

import com.helvetiaguard.account.Account;
import com.helvetiaguard.alert.AlertService;
import com.helvetiaguard.customer.Customer;
import com.helvetiaguard.risk.rules.*;
import com.helvetiaguard.transaction.FinancialTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RiskEngineServiceTest {

    private RiskEngineService riskEngineService;
    private List<RiskAssessment> savedAssessments;
    private List<String> alertsCreated;

    @BeforeEach
    void setUp() {
        savedAssessments = new ArrayList<>();
        alertsCreated = new ArrayList<>();

        List<RiskRule> rules = List.of(
            new HighAmountRiskRule(),
            new HighRiskCountryRiskRule(),
            new InternationalTransactionRiskRule(),
            new UnusualCurrencyRiskRule(),
            new StructuringRiskRule(),
            new HighRiskCustomerProfileRiskRule(),
            new NewAccountHighAmountRiskRule()
        );

        // Stub repository — saves to in-memory list
        RiskAssessmentRepository stubRepo = new RiskAssessmentRepository() {
            @Override
            public RiskAssessment save(RiskAssessment entity) {
                entity = RiskAssessment.builder()
                    .id((long) savedAssessments.size() + 1)
                    .transaction(entity.getTransaction())
                    .score(entity.getScore())
                    .level(entity.getLevel())
                    .explanations(entity.getExplanations())
                    .createdAt(LocalDateTime.now())
                    .build();
                savedAssessments.add(entity);
                return entity;
            }
            // Unused operations — safe minimal stubs
            @Override public <S extends RiskAssessment> List<S> saveAll(Iterable<S> entities) { return List.of(); }
            @Override public Optional<RiskAssessment> findById(Long id) { return Optional.empty(); }
            @Override public boolean existsById(Long id) { return false; }
            @Override public List<RiskAssessment> findAll() { return savedAssessments; }
            @Override public List<RiskAssessment> findAllById(Iterable<Long> ids) { return List.of(); }
            @Override public long count() { return savedAssessments.size(); }
            @Override public void deleteById(Long id) {}
            @Override public void delete(RiskAssessment entity) {}
            @Override public void deleteAllById(Iterable<? extends Long> ids) {}
            @Override public void deleteAll(Iterable<? extends RiskAssessment> entities) {}
            @Override public void deleteAll() {}
            @Override public void flush() {}
            @Override public <S extends RiskAssessment> S saveAndFlush(S entity) { return entity; }
            @Override public <S extends RiskAssessment> List<S> saveAllAndFlush(Iterable<S> entities) { return List.of(); }
            @Override public void deleteAllInBatch(Iterable<RiskAssessment> entities) {}
            @Override public void deleteAllByIdInBatch(Iterable<Long> ids) {}
            @Override public void deleteAllInBatch() {}
            @Override public RiskAssessment getOne(Long id) { return null; }
            @Override public RiskAssessment getById(Long id) { return null; }
            @Override public RiskAssessment getReferenceById(Long id) { return null; }
            @Override public <S extends RiskAssessment> Optional<S> findOne(org.springframework.data.domain.Example<S> example) { return Optional.empty(); }
            @Override public <S extends RiskAssessment> List<S> findAll(org.springframework.data.domain.Example<S> example) { return List.of(); }
            @Override public <S extends RiskAssessment> List<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Sort sort) { return List.of(); }
            @Override public <S extends RiskAssessment> org.springframework.data.domain.Page<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Pageable pageable) { return org.springframework.data.domain.Page.empty(); }
            @Override public <S extends RiskAssessment> long count(org.springframework.data.domain.Example<S> example) { return 0; }
            @Override public <S extends RiskAssessment> boolean exists(org.springframework.data.domain.Example<S> example) { return false; }
            @Override public <S extends RiskAssessment, R> R findBy(org.springframework.data.domain.Example<S> example, java.util.function.Function<org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
            @Override public List<RiskAssessment> findAll(org.springframework.data.domain.Sort sort) { return List.of(); }
            @Override public org.springframework.data.domain.Page<RiskAssessment> findAll(org.springframework.data.domain.Pageable pageable) { return org.springframework.data.domain.Page.empty(); }
            @Override public Optional<RiskAssessment> findByTransactionId(Long transactionId) { return Optional.empty(); }
        };

        // Stub AlertService — records calls without real persistence
        AlertService stubAlertService = new AlertService(null, null) {
            @Override
            public com.helvetiaguard.alert.Alert createAlert(RiskAssessment assessment, String actorEmail) {
                alertsCreated.add("alert-for-level-" + assessment.getLevel());
                return null;
            }
        };

        riskEngineService = new RiskEngineService(rules, stubRepo, stubAlertService);
    }

    private FinancialTransaction buildTx(BigDecimal amount, String destCountry, Customer.RiskProfile profile) {
        Customer customer = Customer.builder().riskProfile(profile).country("CH").build();
        Account account = Account.builder()
            .customer(customer)
            .currency(Account.Currency.CHF)
            .createdAt(LocalDateTime.now().minusDays(60))
            .build();
        return FinancialTransaction.builder()
            .account(account)
            .amount(amount)
            .currency(FinancialTransaction.Currency.CHF)
            .destinationCountry(destCountry)
            .channel(FinancialTransaction.Channel.TRANSFER)
            .type(FinancialTransaction.Type.OUTGOING)
            .build();
    }

    @Test
    void lowRiskTransaction_producesLowLevel() {
        var tx = buildTx(new BigDecimal("500"), "CH", Customer.RiskProfile.LOW);
        var assessment = riskEngineService.evaluateAndPersist(tx, "analyst@test.com");
        assertThat(assessment.getLevel()).isEqualTo(RiskAssessment.Level.LOW);
        assertThat(alertsCreated).isEmpty();
    }

    @Test
    void highAmountToHighRiskCountry_triggersAlert() {
        var tx = buildTx(new BigDecimal("250000"), "IR", Customer.RiskProfile.HIGH);
        var assessment = riskEngineService.evaluateAndPersist(tx, "analyst@test.com");
        assertThat(assessment.getScore().intValue()).isGreaterThan(60);
        assertThat(alertsCreated).hasSize(1);
    }

    @Test
    void scoreIsCappedAt100() {
        var tx = buildTx(new BigDecimal("500000"), "KP", Customer.RiskProfile.HIGH);
        var assessment = riskEngineService.evaluateAndPersist(tx, "analyst@test.com");
        assertThat(assessment.getScore().intValue()).isLessThanOrEqualTo(100);
    }
}
