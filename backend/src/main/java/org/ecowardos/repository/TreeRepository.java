package org.ecowardos.repository;

import org.ecowardos.entity.Tree;
import org.ecowardos.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TreeRepository extends JpaRepository<Tree, UUID> {
    Optional<Tree> findByTreeCode(String treeCode);

    List<Tree> findByWard(Ward ward);

    List<Tree> findByHealthStatus(String healthStatus);

    List<Tree> findBySeverity(String severity);

    List<Tree> findByOrderByPriorityScoreDesc();

    @Query("SELECT t FROM Tree t WHERE " +
           "(:wardId IS NULL OR t.ward.id = :wardId) AND " +
           "(:healthStatus IS NULL OR t.healthStatus = :healthStatus) AND " +
           "(:severity IS NULL OR t.severity = :severity) AND " +
           "(:query IS NULL OR LOWER(t.treeCode) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(t.species) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(t.commonName) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Tree> filterTrees(
            @Param("wardId") UUID wardId,
            @Param("healthStatus") String healthStatus,
            @Param("severity") String severity,
            @Param("query") String query
    );

    @Query("SELECT t FROM Tree t WHERE t.latitude BETWEEN :minLat AND :maxLat AND t.longitude BETWEEN :minLng AND :maxLng")
    List<Tree> findTreesInBoundingBox(
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );

    long countByHealthStatus(String healthStatus);
    long countBySeverity(String severity);
}
