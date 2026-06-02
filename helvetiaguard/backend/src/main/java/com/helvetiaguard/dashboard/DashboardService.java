package com.helvetiaguard.dashboard;

import com.helvetiaguard.alert.Alert;
import com.helvetiaguard.alert.AlertDto;
import com.helvetiaguard.alert.AlertRepository;
import com.helvetiaguard.risk.RiskAssessment;
import com.helvetiaguard.risk.RiskAssessmentRepository;
import com.helvetiaguard.transaction.TransactionDto;
import com.helvetiaguard.transaction.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;

    @Transactional(readOnly = true)
    public DashboardDto.Summary getSummary() {
        long totalTransactions = transactionRepository.count();
        long openAlerts = alertRepository.countOpen();
        long highRiskAlerts = alertRepository.countHighRisk();
        long criticalAlerts = alertRepository.countCritical();

        Map<String, Long> riskDistribution = riskAssessmentRepository.findAll().stream()
            .collect(Collectors.groupingBy(ra -> ra.getLevel().name(), Collectors.counting()));

        List<TransactionDto.Response> recentTransactions = transactionRepository
            .findRecentTransactions(LocalDateTime.now().minusDays(7))
            .stream()
            .limit(10)
            .map(TransactionDto.Response::from)
            .toList();

        List<AlertDto.Response> recentAlerts = alertRepository.findAllOrderByCreatedAtDesc()
            .stream()
            .limit(10)
            .map(AlertDto.Response::from)
            .toList();

        return new DashboardDto.Summary(
            totalTransactions, openAlerts, highRiskAlerts, criticalAlerts,
            riskDistribution, recentTransactions, recentAlerts
        );
    }
}
