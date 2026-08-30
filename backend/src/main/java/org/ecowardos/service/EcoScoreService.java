package org.ecowardos.service;

import org.ecowardos.dto.EcoScoreDto;
import org.ecowardos.entity.EcoScoreEvent;
import org.ecowardos.entity.User;
import org.ecowardos.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EcoScoreService {

    private final EcoScoreEventRepository ecoScoreEventRepository;
    private final UserRepository userRepository;
    private final TreeScanRepository treeScanRepository;
    private final CitizenReportRepository citizenReportRepository;
    private final TreeAdoptionRepository treeAdoptionRepository;

    public EcoScoreService(
            EcoScoreEventRepository ecoScoreEventRepository,
            UserRepository userRepository,
            TreeScanRepository treeScanRepository,
            CitizenReportRepository citizenReportRepository,
            TreeAdoptionRepository treeAdoptionRepository
    ) {
        this.ecoScoreEventRepository = ecoScoreEventRepository;
        this.userRepository = userRepository;
        this.treeScanRepository = treeScanRepository;
        this.citizenReportRepository = citizenReportRepository;
        this.treeAdoptionRepository = treeAdoptionRepository;
    }

    @Transactional
    public void awardPoints(User user, int points, String actionType, String description, UUID referenceId) {
        if (user == null) return;

        EcoScoreEvent event = new EcoScoreEvent(user, points, actionType, description, referenceId);
        ecoScoreEventRepository.save(event);

        user.setEcoScore((user.getEcoScore() != null ? user.getEcoScore() : 0) + points);
        userRepository.save(user);
    }

    public EcoScoreDto.UserScoreSummary getUserSummary(User user) {
        if (user == null) {
            return new EcoScoreDto.UserScoreSummary(0, 1, 0L, 0L, 0L, List.of(), List.of());
        }

        long scans = treeScanRepository.countByUser(user);
        long reports = citizenReportRepository.countByUser(user);
        long adoptions = treeAdoptionRepository.countByUserAndStatus(user, "ACTIVE");

        var events = ecoScoreEventRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .limit(10)
                .map(EcoScoreDto.Event::fromEntity)
                .collect(Collectors.toList());

        List<EcoScoreDto.Badge> badges = new ArrayList<>();
        badges.add(new EcoScoreDto.Badge("first_scan", "Canopy Observer", "Scanned your first urban tree", "Eye", scans >= 1));
        badges.add(new EcoScoreDto.Badge("forester", "Urban Forester", "Scanned 5 or more trees in your ward", "TreePine", scans >= 5));
        badges.add(new EcoScoreDto.Badge("first_report", "Civic Watchdog", "Submitted a verified environmental problem report", "AlertTriangle", reports >= 1));
        badges.add(new EcoScoreDto.Badge("guardian", "Tree Guardian", "Adopted an active tree in your neighborhood", "Heart", adoptions >= 1));
        badges.add(new EcoScoreDto.Badge("century_club", "Green Champion", "Earned over 100 EcoScore points", "Award", (user.getEcoScore() != null && user.getEcoScore() >= 100)));

        return new EcoScoreDto.UserScoreSummary(
                user.getEcoScore() != null ? user.getEcoScore() : 0,
                1,
                scans,
                reports,
                adoptions,
                events,
                badges
        );
    }

    public List<EcoScoreDto.LeaderboardEntry> getLeaderboard() {
        List<User> topUsers = userRepository.findTop10ByOrderByEcoScoreDesc();
        return topUsers.stream().map(u -> new EcoScoreDto.LeaderboardEntry(
                u.getId(),
                u.getFullName(),
                u.getEcoScore() != null ? u.getEcoScore() : 0,
                u.getOrganization() != null ? u.getOrganization() : "Civic Champion",
                treeScanRepository.countByUser(u),
                citizenReportRepository.countByUser(u),
                treeAdoptionRepository.countByUserAndStatus(u, "ACTIVE")
        )).collect(Collectors.toList());
    }
}
