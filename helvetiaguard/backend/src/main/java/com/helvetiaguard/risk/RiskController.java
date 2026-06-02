package com.helvetiaguard.risk;

import com.helvetiaguard.transaction.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risk")
@RequiredArgsConstructor
@Tag(name = "Risk")
public class RiskController {

    private final RiskEngineService riskEngineService;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final TransactionService transactionService;

    @PostMapping("/evaluate/{transactionId}")
    @Operation(summary = "Re-evaluate risk for an existing transaction")
    public RiskAssessmentDto.Response evaluate(@PathVariable Long transactionId) {
        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        var transaction = transactionService.getOrThrow(transactionId);
        var assessment = riskEngineService.evaluateAndPersist(transaction, actor);
        return RiskAssessmentDto.Response.from(assessment);
    }

    @GetMapping("/assessments")
    @Operation(summary = "List all risk assessments")
    public List<RiskAssessmentDto.Response> findAll() {
        return riskAssessmentRepository.findAll().stream().map(RiskAssessmentDto.Response::from).toList();
    }
}
