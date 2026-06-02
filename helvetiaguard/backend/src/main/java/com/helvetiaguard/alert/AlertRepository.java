package com.helvetiaguard.alert;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByStatus(Alert.Status status);

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.status = 'OPEN'")
    long countOpen();

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.riskAssessment.level = 'HIGH'")
    long countHighRisk();

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.riskAssessment.level = 'CRITICAL'")
    long countCritical();

    @Query("SELECT a FROM Alert a ORDER BY a.createdAt DESC")
    List<Alert> findAllOrderByCreatedAtDesc();
}
