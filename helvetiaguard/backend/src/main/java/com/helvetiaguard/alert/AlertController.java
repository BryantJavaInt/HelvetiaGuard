package com.helvetiaguard.alert;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts")
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    @Operation(summary = "List all alerts")
    public List<AlertDto.Response> findAll() {
        return alertService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get alert by ID")
    public AlertDto.Response findById(@PathVariable Long id) {
        return alertService.findById(id);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update alert status")
    public AlertDto.Response updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody AlertDto.UpdateStatusRequest request
    ) {
        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        return alertService.updateStatus(id, request, actor);
    }
}
