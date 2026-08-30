package org.ecowardos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ecowardos.dto.AnalyticsDto;
import org.ecowardos.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Municipal Analytics", description = "Ward-level canopy statistics, recovery rates, and critical hotspots")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/overview")
    @Operation(summary = "Get municipal overview analytics", description = "Aggregates overall tree health distributions, recovery metrics, and ward statistics.")
    public ResponseEntity<AnalyticsDto.Overview> getOverview() {
        return ResponseEntity.ok(analyticsService.getOverview());
    }
}
