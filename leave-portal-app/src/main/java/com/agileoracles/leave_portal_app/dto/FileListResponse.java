package com.agileoracles.leave_portal_app.dto;

import java.time.OffsetDateTime;

public record FileListResponse(

        String objectName,
        String originalFileName,
        String authenticatedUser,
        String leaveCategory,
        OffsetDateTime uploadTimestamp,
        String contentType,
        long fileSize,
        String ociObjectId

) {
}