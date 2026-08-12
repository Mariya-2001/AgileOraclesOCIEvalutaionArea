package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.entity.LeaveRequestEntity;
import com.agileoracles.leave_portal_app.model.CategorizationResult;
import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.StringJoiner;

@Service
public class LeaveRequestPersistenceService {

    private final LeaveRequestRepository repository;

    public LeaveRequestPersistenceService(
            LeaveRequestRepository repository
    ) {
        this.repository = repository;
    }

    public LeaveRequestEntity save(
            MultipartFile file,
            String authenticatedUser,
            CategorizationResult categorizationResult,
            String reasonForLeave,
            OffsetDateTime uploadTimestamp,
            String ociObjectName,
            String ociObjectId
    ) {
        System.out.println("Persistence service was called");

        LeaveRequestEntity entity = new LeaveRequestEntity();

        entity.setAuthenticatedUser(authenticatedUser);
        entity.setReasonForLeave(reasonForLeave);
        entity.setOriginalFileName(file.getOriginalFilename());
        entity.setContentType(file.getContentType());
        entity.setFileSize(file.getSize());

        entity.setLeaveCategory(null);

        entity.setMatchedKeywords(
                joinKeywords(categorizationResult)
        );

        entity.setUploadTimestamp(uploadTimestamp);
        entity.setFileData(readFileBytes(file));
        entity.setOciObjectName(ociObjectName);
        entity.setOciObjectId(ociObjectId);

        LeaveRequestEntity savedEntity = repository.save(entity);

        System.out.println(
                "Repository saved entity with ID: "
                        + savedEntity.getId()
        );

        return savedEntity;
    }

    private byte[] readFileBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "The uploaded file could not be saved",
                    exception
            );
        }
    }

    private String joinKeywords(
            CategorizationResult result
    ) {
        StringJoiner joiner = new StringJoiner(",");

        result.matchedKeywords().forEach(joiner::add);

        return joiner.toString();
    }
}