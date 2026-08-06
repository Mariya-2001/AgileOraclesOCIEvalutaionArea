package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.config.OciProperties;
import com.agileoracles.leave_portal_app.model.OciUploadResult;
import com.oracle.bmc.objectstorage.ObjectStorage;
import com.oracle.bmc.objectstorage.requests.GetNamespaceRequest;
import com.oracle.bmc.objectstorage.requests.PutObjectRequest;
import com.oracle.bmc.objectstorage.responses.GetNamespaceResponse;
import com.oracle.bmc.objectstorage.responses.PutObjectResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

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

            /*
             * Retrieve the namespace automatically from OCI.
             * It is not stored in application.properties.
             */
            String namespace = retrieveNamespace();

            /*
             * Create a unique path/name for the object.
             */
            String objectName = generateObjectName(
                    file.getOriginalFilename(),
                    authenticatedUser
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
                    "OCI namespace: " + namespace
            );

            System.out.println(
                    "OCI bucket: " + properties.getBucketName()
            );

            System.out.println(
                    "OCI object name: " + objectName
            );

            System.out.println(
                    "OCI object ETag: " + objectId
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

    private String retrieveNamespace() {
        GetNamespaceRequest request =
                GetNamespaceRequest.builder().build();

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

    private void validateFile(MultipartFile file) {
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

    private String resolveContentType(MultipartFile file) {
        String contentType = file.getContentType();

        if (contentType == null || contentType.isBlank()) {
            return "text/plain";
        }

        return contentType;
    }

    private String generateObjectName(
            String originalFilename,
            String authenticatedUser
    ) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "leave-request.txt";
        }

        return originalFilename.replaceAll(
                "[^a-zA-Z0-9._-]",
                "_"
        );
    }
}