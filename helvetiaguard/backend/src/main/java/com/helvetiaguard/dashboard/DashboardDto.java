package com.helvetiaguard.dashboard;

import com.helvetiaguard.alert.AlertDto;
import com.helvetiaguard.transaction.TransactionDto;

import java.util.List;
import java.util.Map;

public class DashboardDto {

    public record Summary(
        long totalTransactions,
        long openAlerts,
        long highRiskAlerts,
        long criticalAlerts,
        Map<String, Long> riskDistribution,
        List<TransactionDto.Response> recentTransactions,
        List<AlertDto.Response> recentAlerts
    ) {}
}
