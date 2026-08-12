package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.dto.FileListResponse;
import com.agileoracles.leave_portal_app.dto.LeaveProcessingResponse;
import com.agileoracles.leave_portal_app.entity.LeaveRequestEntity;
import com.agileoracles.leave_portal_app.service.LeaveFileService;
import com.agileoracles.leave_portal_app.service.LeaveRequestProcessingService;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestProcessingService processingService;
    private final LeaveFileService leaveFileService;

    public LeaveRequestController(
            LeaveRequestProcessingService processingService,
            LeaveFileService leaveFileService
    ) {
        this.processingService = processingService;
        this.leaveFileService = leaveFileService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<LeaveProcessingResponse> uploadLeaveRequest(
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal OidcUser authenticatedUser
    ) {

        LeaveProcessingResponse response =
                processingService.process(
                        file,
                        authenticatedUser.getEmail()
                );

        return ResponseEntity.ok(response);
    }

    /*
     * Phase 4 list endpoint.
     */
    @GetMapping("/files")
    public ResponseEntity<List<FileListResponse>> listFiles() {

        return ResponseEntity.ok(
                leaveFileService.listFiles()
        );
    }

    /*
     * Phase 4 download endpoint.
     *
     * Example:
     *
     * /api/leave-requests/files/download
     * ?objectName=App1-Mariya-<timestamp>-sick-leave.txt
     */
    @GetMapping("/files/download")
    public ResponseEntity<ByteArrayResource> downloadFile(
            @RequestParam String objectName
    ) {

        LeaveRequestEntity metadata =
                leaveFileService.findMetadata(
                        objectName
                );

        byte[] fileBytes =
                leaveFileService.downloadFile(
                        objectName
                );

        ByteArrayResource resource =
                new ByteArrayResource(fileBytes);

        String filename =
                metadata.getOriginalFileName();

        String contentType =
                metadata.getContentType();

        MediaType mediaType =
                MediaType.TEXT_PLAIN;

        if (contentType != null
                && !contentType.isBlank()) {

            try {
                mediaType =
                        MediaType.parseMediaType(
                                contentType
                        );
            } catch (Exception ignored) {
                mediaType =
                        MediaType.TEXT_PLAIN;
            }
        }

        ContentDisposition disposition =
                ContentDisposition
                        .attachment()
                        .filename(
                                filename,
                                StandardCharsets.UTF_8
                        )
                        .build();

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(fileBytes.length)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString()
                )
                .body(resource);
    }
}