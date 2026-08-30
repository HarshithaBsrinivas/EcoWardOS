package org.ecowardos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ecowardos.dto.TreeScanDto;
import org.ecowardos.entity.User;
import org.ecowardos.service.AuthService;
import org.ecowardos.service.ScanService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/scans")
@Tag(name = "Tree Scanning & AI Assessment", description = "Multipart tree image upload, computer vision diagnostic, and scoring")
public class ScanController {

    private final ScanService scanService;
    private final AuthService authService;

    public ScanController(ScanService scanService, AuthService authService) {
        this.scanService = scanService;
        this.authService = authService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload & analyze tree photo", description = "Executes botanical computer vision inference, updates tree profile, and computes priority score.")
    public ResponseEntity<TreeScanDto> analyzeTree(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "treeId", required = false) UUID treeId,
            @RequestParam(value = "latitude", required = false) Double latitude,
            @RequestParam(value = "longitude", required = false) Double longitude,
            @RequestParam(value = "locationDescription", required = false) String locationDescription,
            @RequestParam(value = "species", required = false) String species
    ) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(scanService.processScan(
                file, treeId, latitude, longitude, locationDescription, species, currentUser
        ));
    }
}
