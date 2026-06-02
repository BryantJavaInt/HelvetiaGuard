package com.helvetiaguard.risk;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RiskAssessmentDto {

    public record Response(
        Long id,
        Long transactionId,
        BigDecimal score,
        RiskAssessment.Level level,
        String explanations,
        LocalDateTime createdAt
    ) {
        public static Response from(RiskAssessment ra) {
            return new Response(
                ra.getId(),
                ra.getTransaction().getId(),
                ra.getScore(),
                ra.getLevel(),
                ra.getExplanations(),
                ra.getCreatedAt()
            );
        }
    }
}
