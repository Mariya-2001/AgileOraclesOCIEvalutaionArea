package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.dto.FileListResponse;
import com.agileoracles.leave_portal_app.entity.LeaveRequestEntity;
import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;

import com.oracle.bmc.objectstorage.model.ObjectSummary;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class LeaveFileService {

    private final OciObjectStorageService ociObjectStorageService;
    private final LeaveRequestRepository repository;

    public LeaveFileService(
            OciObjectStorageService ociObjectStorageService,
            LeaveRequestRepository repository
    ) {
        this.ociObjectStorageService =
                ociObjectStorageService;

        this.repository =
                repository;
    }

    /*
     * List App2-Mariya objects and enrich them
     * using metadata stored in Oracle.
     */
    public List<FileListResponse> listFiles() {

        List<ObjectSummary> objects =
                ociObjectStorageService.listMyObjects();

        return objects
                .stream()
                .map(this::createFileListResponse)
                .toList();
    }

    private FileListResponse createFileListResponse(
            ObjectSummary object
    ) {

        String objectName =
                object.getName();

        LeaveRequestEntity entity =
                repository
                        .findByOciObjectName(objectName)
                        .orElse(null);

        /*
         * If an OCI object does not yet have matching
         * database metadata, still return the object.
         */
        if (entity == null) {

            return new FileListResponse(
                    objectName,
                    removeDeploymentMarker(objectName),
                    "Not available",
                    "Not available",
                    null,
                    "text/plain",
                    0,
                    null
            );
        }

        return new FileListResponse(
                entity.getOciObjectName(),
                entity.getOriginalFileName(),
                entity.getAuthenticatedUser(),
                entity.getLeaveCategory(),
                entity.getUploadTimestamp(),
                entity.getContentType(),
                entity.getFileSize(),
                entity.getOciObjectId()
        );
    }

    /*
     * Download a file and return its bytes.
     */
    public byte[] downloadFile(
            String objectName
    ) {

        /*
         * Make sure the metadata exists before downloading.
         */
        repository
                .findByOciObjectName(objectName)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "File metadata was not found"
                        )
                );

        try (
                InputStream inputStream =
                        ociObjectStorageService
                                .downloadObject(objectName)
        ) {

            return inputStream.readAllBytes();

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "The OCI object could not be read",
                    exception
            );
        }
    }

    public LeaveRequestEntity findMetadata(
            String objectName
    ) {

        return repository
                .findByOciObjectName(objectName)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "File metadata was not found"
                        )
                );
    }

    private String removeDeploymentMarker(
            String objectName
    ) {

        if (objectName == null) {
            return "";
        }

        return objectName.replace(
                "-App2-Mariya",
                ""
        );
    }
}