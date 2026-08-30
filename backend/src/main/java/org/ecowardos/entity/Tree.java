package org.ecowardos.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trees", indexes = {
    @Index(name = "idx_tree_coords", columnList = "latitude, longitude"),
    @Index(name = "idx_tree_health", columnList = "healthStatus"),
    @Index(name = "idx_tree_priority", columnList = "priorityScore"),
    @Index(name = "idx_tree_ward", columnList = "ward_id")
})
public class Tree {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String treeCode; // e.g. BLR-TREE-02481

    @Column(nullable = false, length = 100)
    private String species; // e.g. Rain Tree (Albizia saman)

    @Column(length = 100)
    private String commonName;

    @Column(length = 255)
    private String locationDescription;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ward_id", nullable = false)
    private Ward ward;

    @Column(nullable = false, length = 30)
    private String healthStatus = "HEALTHY"; // HEALTHY, STRESSED_DRY, POSSIBLY_DISEASED, CRITICAL, INSUFFICIENT_EVIDENCE

    @Column(nullable = false, length = 20)
    private String severity = "LOW"; // NONE, LOW, MEDIUM, HIGH, CRITICAL

    @Column(nullable = false)
    private Double aiConfidence = 0.90;

    @Column(nullable = false)
    private Integer priorityScore = 15; // 0 to 100

    @Column(nullable = false, length = 20)
    private String priorityLevel = "NORMAL"; // NORMAL, MODERATE, HIGH, CRITICAL

    @Column(columnDefinition = "TEXT")
    private String priorityReasonsJson;

    @Column(nullable = false, length = 30)
    private String lifecycleStatus = "ACTIVE"; // ACTIVE, MONITORED, UNDER_INTERVENTION, RECOVERED, REMOVED

    @Column(length = 500)
    private String imageUrl;

    private LocalDateTime lastAssessedAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Tree() {}

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTreeCode() {
        return treeCode;
    }

    public void setTreeCode(String treeCode) {
        this.treeCode = treeCode;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getCommonName() {
        return commonName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(String locationDescription) {
        this.locationDescription = locationDescription;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Ward getWard() {
        return ward;
    }

    public void setWard(Ward ward) {
        this.ward = ward;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public Double getAiConfidence() {
        return aiConfidence;
    }

    public void setAiConfidence(Double aiConfidence) {
        this.aiConfidence = aiConfidence;
    }

    public Integer getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(Integer priorityScore) {
        this.priorityScore = priorityScore;
    }

    public String getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(String priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    public String getPriorityReasonsJson() {
        return priorityReasonsJson;
    }

    public void setPriorityReasonsJson(String priorityReasonsJson) {
        this.priorityReasonsJson = priorityReasonsJson;
    }

    public String getLifecycleStatus() {
        return lifecycleStatus;
    }

    public void setLifecycleStatus(String lifecycleStatus) {
        this.lifecycleStatus = lifecycleStatus;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public LocalDateTime getLastAssessedAt() {
        return lastAssessedAt;
    }

    public void setLastAssessedAt(LocalDateTime lastAssessedAt) {
        this.lastAssessedAt = lastAssessedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
