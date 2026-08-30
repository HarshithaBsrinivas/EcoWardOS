package org.ecowardos.repository;

import org.ecowardos.entity.Tree;
import org.ecowardos.entity.TreeScan;
import org.ecowardos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TreeScanRepository extends JpaRepository<TreeScan, UUID> {
    List<TreeScan> findByTreeOrderByScannedAtDesc(Tree tree);
    List<TreeScan> findByUserOrderByScannedAtDesc(User user);
    long countByUser(User user);
}
