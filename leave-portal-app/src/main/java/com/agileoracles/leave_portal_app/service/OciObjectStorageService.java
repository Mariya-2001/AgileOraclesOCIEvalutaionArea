package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.config.OciProperties;
import com.agileoracles.leave_portal_app.model.OciUploadResult;

import com.oracle.bmc.objectstorage.ObjectStorage;
import com.oracle.bmc.objectstorage.model.ObjectSummary;
import com.oracle.bmc.objectstorage.requests.GetNamespaceRequest;
import com.oracle.bmc.objectstorage.requests.GetObjectRequest;
import com.oracle.bmc.objectstorage.requests.ListObjectsRequest;
import com.oracle.bmc.objectstorage.requests.PutObjectRequest;
import com.oracle.bmc.objectstorage.responses.GetNamespaceResponse;
import com.oracle.bmc.objectstorage.responses.GetObjectResponse;
import com.oracle.bmc.objectstorage.responses.ListObjectsResponse;
import com.oracle.bmc.objectstorage.responses.PutObjectResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class OciObjectStorageService {

    private final ObjectStorage objectStorage;
    private final OciProperties properties;

    public OciObjectStorageService(
            ObjectStorage objectStorage,
            OciProperties properties
    ) {
        this.objectStorage = objectStorage;
        this.properties = properties;
    }

    public OciUploadResult upload(
            MultipartFile file,
            String authenticatedUser
    ) {

        try {

            validateFile(file);

            String namespace = retrieveNamespace();

            String objectName =
                    generateObjectName(
                            file.getOriginalFilename()
                    );

            byte[] fileBytes = file.getBytes();

            PutObjectRequest request =
                    PutObjectRequest.builder()
                            .namespaceName(namespace)
                            .bucketName(properties.getBucketName())
                            .objectName(objectName)
                            .contentType(resolveContentType(file))
                            .contentLength((long) fileBytes.length)
                            .putObjectBody(
                                    new ByteArrayInputStream(fileBytes)
                            )
                            .build();

            PutObjectResponse response =
                    objectStorage.putObject(request);

            String objectId = response.getETag();

            System.out.println(
                    "OCI upload completed successfully"
            );

            System.out.println(
                    "OCI bucket: "
                            + properties.getBucketName()
            );

            System.out.println(
                    "OCI object name: "
                            + objectName
            );

            System.out.println(
                    "OCI object ETag: "
                            + objectId
            );

            return new OciUploadResult(
                    objectName,
                    objectId
            );

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "The uploaded file could not be read for OCI upload",
                    exception
            );

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "The file could not be uploaded to OCI Object Storage: "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    /*
     * Phase 4:
     * List objects belonging only to the configured deployment prefix.
     */
    public List<ObjectSummary> listMyObjects() {

        try {

            String namespace = retrieveNamespace();

            ListObjectsRequest request =
                    ListObjectsRequest.builder()
                            .namespaceName(namespace)
                            .bucketName(properties.getBucketName())
                            .build();

            ListObjectsResponse response =
                    objectStorage.listObjects(request);

            return response
                    .getListObjects()
                    .getObjects()
                    .stream()
                    .filter(object ->
                            belongsToThisDeployment(
                                    object.getName()
                            )
                    )
                    .toList();

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Could not list OCI Object Storage objects: "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    /*
     * Phase 4:
     * Download an OCI object.
     */
    public InputStream downloadObject(
            String objectName
    ) {

        try {

            validateObjectBelongsToDeployment(
                    objectName
            );

            String namespace = retrieveNamespace();

            GetObjectRequest request =
                    GetObjectRequest.builder()
                            .namespaceName(namespace)
                            .bucketName(properties.getBucketName())
                            .objectName(objectName)
                            .build();

            GetObjectResponse response =
                    objectStorage.getObject(request);

            return response.getInputStream();

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Could not download OCI object: "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    private String retrieveNamespace() {

        GetNamespaceRequest request =
                GetNamespaceRequest.builder()
                        .build();

        GetNamespaceResponse response =
                objectStorage.getNamespace(request);

        String namespace = response.getValue();

        if (namespace == null || namespace.isBlank()) {

            throw new IllegalStateException(
                    "OCI returned an empty Object Storage namespace"
            );
        }

        return namespace;
    }

    private void validateFile(
            MultipartFile file
    ) {

        if (file == null) {

            throw new IllegalArgumentException(
                    "The uploaded file is required"
            );
        }

        if (file.isEmpty()) {

            throw new IllegalArgumentException(
                    "The uploaded file is empty"
            );
        }
    }

    private String resolveContentType(
            MultipartFile file
    ) {

        String contentType =
                file.getContentType();

        if (contentType == null
                || contentType.isBlank()) {

            return "text/plain";
        }

        return contentType;
    }

    /*
     * Generate a unique object name for every upload.
     *
     * Example:
     * App1-Mariya-1786530000000-sick-leave.txt
     *
     * Using a timestamp prevents a later upload with the same original
     * filename from overwriting an earlier OCI object.
     */
    private String generateObjectName(
            String originalFilename
    ) {

        String marker =
                getDeploymentMarker();

        String safeFilename;

        if (originalFilename == null
                || originalFilename.isBlank()) {

            safeFilename = "leave-request.txt";

        } else {

            safeFilename =
                    originalFilename.replaceAll(
                            "[^a-zA-Z0-9._-]",
                            "_"
                    );
        }

        return marker
                + "-"
                + System.currentTimeMillis()
                + "-"
                + safeFilename;
    }

    /*
     * Exposed to LeaveFileService so display names can be derived without
     * duplicating or hard-coding the deployment prefix.
     */
    public String getObjectPrefix() {
        return getDeploymentMarker();
    }

    private String getDeploymentMarker() {

        String marker =
                properties.getObjectPrefix();

        if (marker == null
                || marker.isBlank()) {

            throw new IllegalStateException(
                    "OCI object prefix is not configured"
            );
        }

        return marker.trim();
    }

    private boolean belongsToThisDeployment(
            String objectName
    ) {

        if (objectName == null) {
            return false;
        }

        String marker =
                getDeploymentMarker()
                        + "-";

        return objectName.startsWith(marker);
    }

    private void validateObjectBelongsToDeployment(
            String objectName
    ) {

        if (objectName == null
                || objectName.isBlank()) {

            throw new IllegalArgumentException(
                    "OCI object name is required"
            );
        }

        if (!belongsToThisDeployment(objectName)) {

            throw new IllegalArgumentException(
                    "The requested object does not belong to this deployment"
            );
        }
    }
}