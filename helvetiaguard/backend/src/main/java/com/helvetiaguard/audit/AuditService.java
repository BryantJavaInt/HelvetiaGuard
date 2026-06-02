package com.helvetiaguard.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String actorEmail, String action, String entityType,
                    String entityId, String previousValue, String newValue) {
        AuditLog entry = AuditLog.builder()
            .actorEmail(actorEmail)
            .action(action)
            .entityType(entityType)
            .entityId(entityId)
            .previousValue(previousValue)
            .newValue(newValue)
            .build();
        auditLogRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<AuditLogDto.Response> findAll() {
        return auditLogRepository.findAllOrderByCreatedAtDesc().stream()
            .map(AuditLogDto.Response::from).toList();
    }
}
