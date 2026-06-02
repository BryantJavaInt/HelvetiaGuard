package com.helvetiaguard.alert;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AlertDto {

    public record UpdateStatusRequest(
        @NotNull Alert.Status status,
        String reason,
        String assignedTo
    ) {}

    public record Response(
        Long id,
        Long transactionId,
        BigDecimal transactionAmount,
        Long riskAssessmentId,
        BigDecimal riskScore,
        String riskLevel,
        Alert.Status status,
        String reason,
        String assignedTo,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        public static Response from(Alert a) {
            return new Response(
                a.getId(),
                a.getTransaction().getId(),
                a.getTransaction().getAmount(),
                a.getRiskAssessment().getId(),
                a.getRiskAssessment().getScore(),
                a.getRiskAssessment().getLevel().name(),
                a.getStatus(),
                a.getReason(),
                a.getAssignedTo(),
                a.getCreatedAt(),
                a.getUpdatedAt()
            );
        }
    }
}
