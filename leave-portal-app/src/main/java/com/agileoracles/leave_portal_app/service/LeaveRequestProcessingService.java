package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.dto.LeaveProcessingResponse;
import com.agileoracles.leave_portal_app.entity.LeaveRequestEntity;
import com.agileoracles.leave_portal_app.model.CategorizationResult;
import com.agileoracles.leave_portal_app.model.OciUploadResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;

@Service
public class LeaveRequestProcessingService {

    private final FileValidationService fileValidationService;
    private final TextExtractionService textExtractionService;
    private final LeaveCategorizationService categorizationService;
    private final LeaveRequestPersistenceService persistenceService;
    private final OciObjectStorageService ociObjectStorageService;

    public LeaveRequestProcessingService(
            FileValidationService fileValidationService,
            TextExtractionService textExtractionService,
            LeaveCategorizationService categorizationService,
            LeaveRequestPersistenceService persistenceService,
            OciObjectStorageService ociObjectStorageService
    ) {
        this.fileValidationService = fileValidationService;
        this.textExtractionService = textExtractionService;
        this.categorizationService = categorizationService;
        this.persistenceService = persistenceService;
        this.ociObjectStorageService = ociObjectStorageService;
    }

    @Transactional
    public LeaveProcessingResponse process(
            MultipartFile file,
            String authenticatedUser
    ) {
        /*
         * Step 1: Validate the uploaded file.
         * This checks whether the file exists, is not empty,
         * and has a supported file type.
         */
        fileValidationService.validate(file);

        /*
         * Step 2: Read the text content from the uploaded file.
         */
        String content = textExtractionService.extractText(file);

        /*
         * Step 3: Determine the leave category and matched keywords.
         */
        CategorizationResult categorizationResult =
                categorizationService.categorize(content);

        /*
         * Step 4: Create one timestamp that will be used
         * for both the API response and database record.
         */
        OffsetDateTime uploadTimestamp = OffsetDateTime.now();

        /*
         * Step 5: Upload the original file to OCI Object Storage.
         * The service returns the generated object name and ETag.
         */
        OciUploadResult ociUploadResult =
                ociObjectStorageService.upload(
                        file,
                        authenticatedUser
                );

        String ociObjectName = ociUploadResult.objectName();
        String ociObjectId = ociUploadResult.objectId();

        /*
         * Step 6: Save the processed leave request metadata to the Oracle database.
         *
         * This stores:
         * - authenticated user
         * - original file name
         * - file bytes
         * - file size and content type
         * - leave category
         * - matched keywords
         * - timestamp
         * - OCI object name
         * - OCI object ID / ETag
         */
        LeaveRequestEntity savedEntity =
                persistenceService.save(
                        file,
                        authenticatedUser,
                        categorizationResult,
                        content,
                        uploadTimestamp,
                        ociObjectName,
                        ociObjectId
                );

        System.out.println(
                "Leave request saved successfully. Database ID: "
                        + savedEntity.getId()
        );

        System.out.println(
                "OCI object name: " + ociObjectName
        );

        System.out.println(
                "OCI object ID / ETag: " + ociObjectId
        );

        /*
         * Step 7: Return the required API response.
         */
        return new LeaveProcessingResponse(
                authenticatedUser,
                file.getOriginalFilename(),
                "Pending AI Categorization",
                categorizationResult.matchedKeywords(),
                uploadTimestamp,
                ociObjectName,
                ociObjectId
        );
    }
}