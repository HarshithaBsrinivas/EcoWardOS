package org.ecowardos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.ecowardos.dto.CitizenReportDto;
import org.ecowardos.entity.User;
import org.ecowardos.service.AuthService;
import org.ecowardos.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Citizen Reports", description = "Environmental issue reporting and verification")
public class ReportController {

    private final ReportService reportService;
    private final AuthService authService;

    public ReportController(ReportService reportService, AuthService authService) {
        this.reportService = reportService;
        this.authService = authService;
    }

    @PostMapping
    @Operation(summary = "Submit citizen issue report", description = "Submits a report (dry tree, disease, branch hazard) and updates tree priority.")
    public ResponseEntity<CitizenReportDto> submitReport(@Valid @RequestBody CitizenReportDto.CreateRequest request) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(reportService.submitReport(request, currentUser));
    }

    @GetMapping("/my-reports")
    @Operation(summary = "Get my submitted reports", description = "Retrieves all reports filed by the logged-in citizen.")
    public ResponseEntity<List<CitizenReportDto>> getMyReports() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(reportService.getMyReports(currentUser));
    }

    @GetMapping("/tree/{treeId}")
    @Operation(summary = "Get reports for a specific tree", description = "Retrieves citizen reports filed for the specified tree.")
    public ResponseEntity<List<CitizenReportDto>> getTreeReports(@PathVariable UUID treeId) {
        return ResponseEntity.ok(reportService.getTreeReports(treeId));
    }
}
