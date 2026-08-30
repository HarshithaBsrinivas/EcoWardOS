package org.ecowardos.service;

import org.ecowardos.entity.*;
import org.ecowardos.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final WardRepository wardRepository;
    private final TreeRepository treeRepository;
    private final TreeScanRepository treeScanRepository;
    private final CitizenReportRepository citizenReportRepository;
    private final TreeAdoptionRepository treeAdoptionRepository;
    private final InterventionCaseRepository interventionCaseRepository;
    private final RecoveryVerificationRepository recoveryVerificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final PriorityEngine priorityEngine;

    public DataSeeder(
            UserRepository userRepository,
            WardRepository wardRepository,
            TreeRepository treeRepository,
            TreeScanRepository treeScanRepository,
            CitizenReportRepository citizenReportRepository,
            TreeAdoptionRepository treeAdoptionRepository,
            InterventionCaseRepository interventionCaseRepository,
            RecoveryVerificationRepository recoveryVerificationRepository,
            PasswordEncoder passwordEncoder,
            PriorityEngine priorityEngine
    ) {
        this.userRepository = userRepository;
        this.wardRepository = wardRepository;
        this.treeRepository = treeRepository;
        this.treeScanRepository = treeScanRepository;
        this.citizenReportRepository = citizenReportRepository;
        this.treeAdoptionRepository = treeAdoptionRepository;
        this.interventionCaseRepository = interventionCaseRepository;
        this.recoveryVerificationRepository = recoveryVerificationRepository;
        this.passwordEncoder = passwordEncoder;
        this.priorityEngine = priorityEngine;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            logger.info("Database already seeded with demo environment data.");
            return;
        }

        logger.info("Seeding EcoWardOS demo municipal dataset for Bengaluru...");

        // 1. Seed Users
        String encodedPassword = passwordEncoder.encode("Password123!");

        User citizen = new User("citizen@ecowardos.org", encodedPassword, "Aarav Sharma", Role.ROLE_CITIZEN);
        citizen.setEcoScore(185);
        citizen.setPhone("+91 98765 43210");
        citizen.setOrganization("Indiranagar Resident Welfare Association");
        userRepository.save(citizen);

        User citizen2 = new User("priya.nair@ecowardos.org", encodedPassword, "Priya Nair", Role.ROLE_CITIZEN);
        citizen2.setEcoScore(240);
        citizen2.setPhone("+91 98450 11223");
        citizen2.setOrganization("Bengaluru Canopy Volunteers");
        userRepository.save(citizen2);

        User authority = new User("authority@ecowardos.org", encodedPassword, "Dr. K. Venkatesh", Role.ROLE_AUTHORITY);
        authority.setEcoScore(320);
        authority.setPhone("+91 94480 55443");
        authority.setOrganization("BBMP Urban Forestry Division - East Zone");
        userRepository.save(authority);

        User admin = new User("admin@ecowardos.org", encodedPassword, "EcoWardOS Admin", Role.ROLE_ADMIN);
        admin.setEcoScore(500);
        userRepository.save(admin);

        // 2. Seed Wards (Bengaluru)
        Ward wardIndiranagar = wardRepository.save(new Ward("W-082", "Indiranagar (Hoysala Nagar)", "Bengaluru", "East", 12.9784, 77.6408));
        Ward wardKoramangala = wardRepository.save(new Ward("W-151", "Koramangala 4th Block", "Bengaluru", "South", 12.9352, 77.6245));
        Ward wardMalleshwaram = wardRepository.save(new Ward("W-065", "Malleshwaram 8th Cross", "Bengaluru", "West", 13.0031, 77.5643));
        Ward wardJayanagar = wardRepository.save(new Ward("W-168", "Jayanagar 4th Block", "Bengaluru", "South", 12.9298, 77.5843));
        Ward wardWhitefield = wardRepository.save(new Ward("W-084", "Whitefield (ITPL Main Rd)", "Bengaluru", "Mahadevapura", 12.9698, 77.7499));

        // 3. Seed Realistic Trees
        Tree t1 = createTree("BLR-TREE-01042", "Rain Tree (Albizia saman)", "Rain Tree", "100ft Road, near 12th Main Junction", 12.9772, 77.6412, wardIndiranagar, "CRITICAL", "CRITICAL", 0.94, "/images/demo-tree-dry.jpg");
        Tree t2 = createTree("BLR-TREE-01043", "Gulmohar (Delonix regia)", "Royal Poinciana", "CMH Road, opposite Metro Pillar 42", 12.9805, 77.6430, wardIndiranagar, "POSSIBLY_DISEASED", "HIGH", 0.89, "/images/demo-tree-diseased.jpg");
        Tree t3 = createTree("BLR-TREE-01044", "Copperpod (Peltophorum pterocarpum)", "Yellow Flame", "Defence Colony 6th Cross", 12.9735, 77.6445, wardIndiranagar, "HEALTHY", "LOW", 0.95, "/images/demo-tree-healthy.jpg");
        Tree t4 = createTree("BLR-TREE-02081", "Neem (Azadirachta indica)", "Sacred Neem", "80ft Road, 4th Block", 12.9340, 77.6230, wardKoramangala, "STRESSED_DRY", "MEDIUM", 0.86, "/images/demo-tree-dry.jpg");
        Tree t5 = createTree("BLR-TREE-02082", "Mahua (Madhuca longifolia)", "Indian Butter Tree", "ST Bed Layout 1st Main", 12.9290, 77.6280, wardKoramangala, "HEALTHY", "LOW", 0.97, "/images/demo-tree-healthy.jpg");
        Tree t6 = createTree("BLR-TREE-03019", "Peepal (Ficus religiosa)", "Sacred Fig", "Sampige Road, 8th Cross", 13.0045, 77.5660, wardMalleshwaram, "CRITICAL", "CRITICAL", 0.96, "/images/demo-tree-dry.jpg");
        Tree t7 = createTree("BLR-TREE-03020", "Jacaranda (Jacaranda mimosifolia)", "Blue Jacaranda", "Margosa Road, near Circle", 13.0012, 77.5630, wardMalleshwaram, "HEALTHY", "LOW", 0.92, "/images/demo-tree-healthy.jpg");
        Tree t8 = createTree("BLR-TREE-04055", "Tabebuia Rosea", "Pink Trumpet Tree", "South End Circle Promenade", 12.9280, 77.5815, wardJayanagar, "STRESSED_DRY", "MEDIUM", 0.85, "/images/demo-tree-dry.jpg");
        Tree t9 = createTree("BLR-TREE-05012", "Indian Rosewood (Dalbergia latifolia)", "Sheesham", "Whitefield Main Rd, near Nexus Mall", 12.9680, 77.7510, wardWhitefield, "POSSIBLY_DISEASED", "HIGH", 0.91, "/images/demo-tree-diseased.jpg");

        // 4. Seed Tree Scans
        createScan(t1, citizen, "CRITICAL", "CRITICAL", 0.94, "Extensive crown dieback & leaf browning", "Urgent root aeration and deep hydration needed");
        createScan(t2, citizen2, "POSSIBLY_DISEASED", "HIGH", 0.89, "Canopy chlorosis and fungal bracket growth", "Schedule arborist fungal remediation");
        createScan(t3, citizen, "HEALTHY", "LOW", 0.95, "Lush green canopy, active chlorophyll reflectance", "Maintain routine seasonal inspection");
        createScan(t4, citizen2, "STRESSED_DRY", "MEDIUM", 0.86, "Moisture stress, dry soil compaction", "Deep watering 40L and organic mulch layer");

        // 5. Seed Citizen Reports
        CitizenReport r1 = new CitizenReport();
        r1.setTree(t1);
        r1.setUser(citizen);
        r1.setCategory("DRY_TREE");
        r1.setDescription("Tree canopy on 100ft road appears severely withered and dry. Road widening work damaged top soil layer.");
        r1.setStatus("TRIAGED");
        r1.setSeverity("CRITICAL");
        r1.setCreatedAt(LocalDateTime.now().minusDays(3));
        r1.setUpdatedAt(LocalDateTime.now().minusDays(2));
        citizenReportRepository.save(r1);

        CitizenReport r2 = new CitizenReport();
        r2.setTree(t2);
        r2.setUser(citizen2);
        r2.setCategory("SUSPECTED_DISEASE");
        r2.setDescription("Fungal spores and leaf yellowing on lower branches.");
        r2.setStatus("SUBMITTED");
        r2.setSeverity("HIGH");
        r2.setCreatedAt(LocalDateTime.now().minusDays(1));
        r2.setUpdatedAt(LocalDateTime.now().minusDays(1));
        citizenReportRepository.save(r2);

        // 6. Seed Tree Adoptions
        TreeAdoption a1 = new TreeAdoption(t3, citizen, "Watering tree base every Saturday morning with neighborhood group.");
        a1.setAdoptedAt(LocalDateTime.now().minusMonths(2));
        treeAdoptionRepository.save(a1);

        TreeAdoption a2 = new TreeAdoption(t5, citizen2, "Monitoring growth and reporting health monthly.");
        a2.setAdoptedAt(LocalDateTime.now().minusWeeks(3));
        treeAdoptionRepository.save(a2);

        // 7. Seed Municipal Interventions
        InterventionCase inv1 = new InterventionCase();
        inv1.setTree(t1);
        inv1.setAssignedTo(authority);
        inv1.setPriorityScore(88);
        inv1.setStatus("IN_PROGRESS");
        inv1.setInterventionType("WATERING");
        inv1.setActionNotes("Municipal water tanker dispatched for 200L root injection. Decompacting soil ring around trunk.");
        inv1.setAssignedAt(LocalDateTime.now().minusDays(2));
        inv1.setCreatedAt(LocalDateTime.now().minusDays(3));
        inv1.setUpdatedAt(LocalDateTime.now().minusHours(4));
        interventionCaseRepository.save(inv1);

        InterventionCase inv2 = new InterventionCase();
        inv2.setTree(t6);
        inv2.setPriorityScore(92);
        inv2.setStatus("REPORTED");
        inv2.setInterventionType("SOIL_AERATION");
        inv2.setActionNotes("Auto-triaged by AI Priority Engine. High pedestrian safety risk on Sampige Road.");
        inv2.setCreatedAt(LocalDateTime.now().minusDays(1));
        inv2.setUpdatedAt(LocalDateTime.now().minusDays(1));
        interventionCaseRepository.save(inv2);

        // Recalculate priority scores for all seeded trees
        for (Tree t : List.of(t1, t2, t3, t4, t5, t6, t7, t8, t9)) {
            long reports = citizenReportRepository.countByTreeAndStatus(t, "SUBMITTED");
            boolean hasPending = interventionCaseRepository.findTopByTreeOrderByCreatedAtDesc(t)
                    .map(i -> !"CLOSED".equals(i.getStatus()) && !"VERIFIED_RECOVERED".equals(i.getStatus()))
                    .orElse(false);
            var pr = priorityEngine.calculatePriority(t, reports, true, hasPending);
            t.setPriorityScore(pr.score());
            t.setPriorityLevel(pr.level());
            t.setPriorityReasonsJson(pr.reasonsJson());
            treeRepository.save(t);
        }

        logger.info("EcoWardOS demo municipal dataset successfully initialized.");
    }

    private Tree createTree(
            String code, String species, String commonName, String loc,
            Double lat, Double lng, Ward ward, String health, String severity, Double conf, String img
    ) {
        Tree t = new Tree();
        t.setTreeCode(code);
        t.setSpecies(species);
        t.setCommonName(commonName);
        t.setLocationDescription(loc);
        t.setLatitude(lat);
        t.setLongitude(lng);
        t.setWard(ward);
        t.setHealthStatus(health);
        t.setSeverity(severity);
        t.setAiConfidence(conf);
        t.setImageUrl(img);
        t.setLifecycleStatus("ACTIVE");
        t.setLastAssessedAt(LocalDateTime.now().minusDays((int) (Math.random() * 20)));
        t.setCreatedAt(LocalDateTime.now().minusMonths(3));
        t.setUpdatedAt(LocalDateTime.now());
        return treeRepository.save(t);
    }

    private void createScan(Tree tree, User user, String cond, String sev, Double conf, String exp, String rec) {
        TreeScan s = new TreeScan();
        s.setTree(tree);
        s.setUser(user);
        s.setCondition(cond);
        s.setSeverity(sev);
        s.setConfidence(conf);
        s.setImageUrl(tree.getImageUrl());
        s.setLatitude(tree.getLatitude());
        s.setLongitude(tree.getLongitude());
        s.setExplanation(exp);
        s.setRecommendation(rec);
        s.setIndicatorsJson("[\"" + exp + "\"]");
        s.setScannedAt(LocalDateTime.now().minusDays((int) (Math.random() * 10)));
        treeScanRepository.save(s);
    }
}
