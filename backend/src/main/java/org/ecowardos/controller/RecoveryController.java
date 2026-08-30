package org.ecowardos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ecowardos.dto.RecoveryVerificationDto;
import org.ecowardos.entity.User;
import org.ecowardos.service.AuthService;
import org.ecowardos.service.RecoveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recovery")
@Tag(name = "Recovery Verification", description = "Closed-loop post-intervention verification audits")
public class RecoveryController {

    private final RecoveryService recoveryService;
    private final AuthService authService;

    public RecoveryController(RecoveryService recoveryService, AuthService authService) {
        this.recoveryService = recoveryService;
        this.authService = authService;
    }

    @PostMapping("/verify")
    @Operation(summary = "Submit recovery verification", description = "Audits post-intervention recovery with photo evidence and updates tree health status.")
    public ResponseEntity<RecoveryVerificationDto> submitVerification(@RequestBody RecoveryVerificationDto.VerifyRequest request) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(recoveryService.submitVerification(request, currentUser));
    }

    @GetMapping("/tree/{treeId}")
    @Operation(summary = "Get recovery history for a tree", description = "Retrieves all verification audits for a tree.")
    public ResponseEntity<List<RecoveryVerificationDto>> getTreeVerifications(@PathVariable UUID treeId) {
        return ResponseEntity.ok(recoveryService.getTreeVerifications(treeId));
    }
}
