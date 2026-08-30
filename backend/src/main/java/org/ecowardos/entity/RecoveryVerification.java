package org.ecowardos.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recovery_verifications")
public class RecoveryVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "intervention_case_id", nullable = false)
    private InterventionCase interventionCase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tree_id", nullable = false)
    private Tree tree;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_user_id", nullable = false)
    private User verifiedBy;

    @Column(nullable = false, length = 500)
    private String verificationImageUrl;

    @Column(nullable = false, length = 30)
    private String outcome = "RECOVERED"; // RECOVERED, NEEDS_FOLLOW_UP, NOT_RECOVERED

    @Column(nullable = false, length = 30)
    private String assessedHealthStatus = "HEALTHY";

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private LocalDateTime verifiedAt = LocalDateTime.now();

    public RecoveryVerification() {}

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public InterventionCase getInterventionCase() {
        return interventionCase;
    }

    public void setInterventionCase(InterventionCase interventionCase) {
        this.interventionCase = interventionCase;
    }

    public Tree getTree() {
        return tree;
    }

    public void setTree(Tree tree) {
        this.tree = tree;
    }

    public User getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(User verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public String getVerificationImageUrl() {
        return verificationImageUrl;
    }

    public void setVerificationImageUrl(String verificationImageUrl) {
        this.verificationImageUrl = verificationImageUrl;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public String getAssessedHealthStatus() {
        return assessedHealthStatus;
    }

    public void setAssessedHealthStatus(String assessedHealthStatus) {
        this.assessedHealthStatus = assessedHealthStatus;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}
