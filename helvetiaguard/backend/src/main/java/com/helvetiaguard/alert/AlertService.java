package com.helvetiaguard.alert;

import com.helvetiaguard.audit.AuditService;
import com.helvetiaguard.exception.NotFoundException;
import com.helvetiaguard.risk.RiskAssessment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;
    private final AuditService auditService;

    @Transactional
    public Alert createAlert(RiskAssessment assessment, String actorEmail) {
        Alert alert = Alert.builder()
            .transaction(assessment.getTransaction())
            .riskAssessment(assessment)
            .status(Alert.Status.OPEN)
            .reason("Automatic alert: risk level " + assessment.getLevel()
                + " (score " + assessment.getScore() + ")")
            .build();
        Alert saved = alertRepository.save(alert);

        auditService.log(actorEmail, "CREATE_ALERT", "Alert",
            String.valueOf(saved.getId()), null,
            "status=OPEN risk=" + assessment.getLevel());

        return saved;
    }

    @Transactional(readOnly = true)
    public List<AlertDto.Response> findAll() {
        return alertRepository.findAllOrderByCreatedAtDesc().stream().map(AlertDto.Response::from).toList();
    }

    @Transactional(readOnly = true)
    public AlertDto.Response findById(Long id) {
        return AlertDto.Response.from(getOrThrow(id));
    }

    @Transactional
    public AlertDto.Response updateStatus(Long id, AlertDto.UpdateStatusRequest req, String actorEmail) {
        Alert alert = getOrThrow(id);
        String previous = alert.getStatus().name();

        alert.setStatus(req.status());
        if (req.reason() != null) alert.setReason(req.reason());
        if (req.assignedTo() != null) alert.setAssignedTo(req.assignedTo());

        Alert saved = alertRepository.save(alert);

        auditService.log(actorEmail, "UPDATE_ALERT_STATUS", "Alert",
            String.valueOf(id), "status=" + previous, "status=" + req.status());

        return AlertDto.Response.from(saved);
    }

    public Alert getOrThrow(Long id) {
        return alertRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Alert not found: " + id));
    }
}
