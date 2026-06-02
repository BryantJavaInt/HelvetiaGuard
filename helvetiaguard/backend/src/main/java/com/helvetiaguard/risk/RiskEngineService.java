package com.helvetiaguard.risk;

import com.helvetiaguard.alert.AlertService;
import com.helvetiaguard.transaction.FinancialTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RiskEngineService {

    private final List<RiskRule> rules;
    private final RiskAssessmentRepository riskAssessmentRepository;
    @Lazy
    private final AlertService alertService;

    @Transactional
    public RiskAssessment evaluateAndPersist(FinancialTransaction transaction, String actorEmail) {
        List<String> explanations = new ArrayList<>();
        int totalScore = 0;

        for (RiskRule rule : rules) {
            RiskRule.RiskContribution contribution = rule.evaluate(transaction);
            if (contribution.hasContribution()) {
                totalScore += contribution.score();
                explanations.add(contribution.explanation());
            }
        }

        int clampedScore = Math.min(totalScore, 100);
        RiskAssessment.Level level = RiskAssessment.Level.from(clampedScore);

        RiskAssessment assessment = RiskAssessment.builder()
            .transaction(transaction)
            .score(BigDecimal.valueOf(clampedScore))
            .level(level)
            .explanations(explanations.isEmpty() ? "No risk factors detected" : String.join("; ", explanations))
            .build();

        RiskAssessment saved = riskAssessmentRepository.save(assessment);

        if (level == RiskAssessment.Level.HIGH || level == RiskAssessment.Level.CRITICAL) {
            alertService.createAlert(saved, actorEmail);
        }

        return saved;
    }

    public RiskAssessmentDto.Response evaluateOnly(FinancialTransaction transaction) {
        List<String> explanations = new ArrayList<>();
        int totalScore = 0;

        for (RiskRule rule : rules) {
            RiskRule.RiskContribution contribution = rule.evaluate(transaction);
            if (contribution.hasContribution()) {
                totalScore += contribution.score();
                explanations.add(contribution.explanation());
            }
        }

        int clampedScore = Math.min(totalScore, 100);
        return new RiskAssessmentDto.Response(
            null, transaction.getId(), BigDecimal.valueOf(clampedScore),
            RiskAssessment.Level.from(clampedScore),
            explanations.isEmpty() ? "No risk factors detected" : String.join("; ", explanations),
            null
        );
    }
}
