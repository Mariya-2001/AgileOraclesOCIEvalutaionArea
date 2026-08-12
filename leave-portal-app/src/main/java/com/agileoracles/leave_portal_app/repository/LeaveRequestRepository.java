package com.agileoracles.leave_portal_app.repository;

import com.agileoracles.leave_portal_app.entity.LeaveRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequestEntity, Long> {

    /*
     * There may be older duplicate database rows for the same OCI object name.
     * Returning only the newest row prevents NonUniqueResultException while
     * still using the metadata that best matches the current OCI object.
     */
    Optional<LeaveRequestEntity>
    findFirstByOciObjectNameOrderByUploadTimestampDesc(
            String ociObjectName
    );

    /*
     * Phase 5:
     *
     * Find records that:
     * 1. Have no category yet.
     * 2. Have a reason available for the LLM.
     */
    List<LeaveRequestEntity>
    findByLeaveCategoryIsNullAndReasonForLeaveIsNotNull();
}
