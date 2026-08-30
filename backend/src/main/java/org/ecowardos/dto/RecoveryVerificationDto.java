package org.ecowardos.dto;

import org.ecowardos.entity.RecoveryVerification;

import java.time.LocalDateTime;
import java.util.UUID;

public record RecoveryVerificationDto(
        UUID id,
        UUID interventionCaseId,
        UUID treeId,
        String treeCode,
        UUID verifiedByUserId,
        String verifiedByFullName,
        String verificationImageUrl,
        String outcome,
        String assessedHealthStatus,
        String notes,
        LocalDateTime verifiedAt
) {
    public static RecoveryVerificationDto fromEntity(RecoveryVerification v) {
        if (v == null) return null;
        return new RecoveryVerificationDto(
                v.getId(),
                v.getInterventionCase() != null ? v.getInterventionCase().getId() : null,
                v.getTree() != null ? v.getTree().getId() : null,
                v.getTree() != null ? v.getTree().getTreeCode() : null,
                v.getVerifiedBy() != null ? v.getVerifiedBy().getId() : null,
                v.getVerifiedBy() != null ? v.getVerifiedBy().getFullName() : null,
                v.getVerificationImageUrl(),
                v.getOutcome(),
                v.getAssessedHealthStatus(),
                v.getNotes(),
                v.getVerifiedAt()
        );
    }

    public record VerifyRequest(
            UUID interventionCaseId,
            String verificationImageUrl,
            String outcome,
            String assessedHealthStatus,
            String notes
    ) {}
}
