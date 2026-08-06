package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.dto.LeaveProcessingResponse;
import com.agileoracles.leave_portal_app.service.LeaveRequestProcessingService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestProcessingService processingService;

    public LeaveRequestController(
            LeaveRequestProcessingService processingService
    ) {
        this.processingService = processingService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<LeaveProcessingResponse> uploadLeaveRequest(
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal OidcUser authenticatedUser
    ) {
        LeaveProcessingResponse response = processingService.process(
                file,
                authenticatedUser.getEmail()
        );

        return ResponseEntity.ok(response);
    }
}