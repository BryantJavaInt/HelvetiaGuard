package com.helvetiaguard.audit;

import java.time.LocalDateTime;

public class AuditLogDto {

    public record Response(
        Long id,
        String actorEmail,
        String action,
        String entityType,
        String entityId,
        String previousValue,
        String newValue,
        LocalDateTime createdAt
    ) {
        public static Response from(AuditLog log) {
            return new Response(
                log.getId(),
                log.getActorEmail(),
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getPreviousValue(),
                log.getNewValue(),
                log.getCreatedAt()
            );
        }
    }
}
