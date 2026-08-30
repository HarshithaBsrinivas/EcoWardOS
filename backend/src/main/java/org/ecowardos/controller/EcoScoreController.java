package org.ecowardos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ecowardos.dto.EcoScoreDto;
import org.ecowardos.entity.User;
import org.ecowardos.service.AuthService;
import org.ecowardos.service.EcoScoreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ecoscore")
@Tag(name = "EcoScore & Gamification", description = "Civic contribution score ledger and community leaderboard")
public class EcoScoreController {

    private final EcoScoreService ecoScoreService;
    private final AuthService authService;

    public EcoScoreController(EcoScoreService ecoScoreService, AuthService authService) {
        this.ecoScoreService = ecoScoreService;
        this.authService = authService;
    }

    @GetMapping("/my-score")
    @Operation(summary = "Get user EcoScore summary", description = "Returns score, rank, badges, and contribution history.")
    public ResponseEntity<EcoScoreDto.UserScoreSummary> getMyScoreSummary() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(ecoScoreService.getUserSummary(currentUser));
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Get community leaderboard", description = "Lists top contributors across all wards.")
    public ResponseEntity<List<EcoScoreDto.LeaderboardEntry>> getLeaderboard() {
        return ResponseEntity.ok(ecoScoreService.getLeaderboard());
    }
}
