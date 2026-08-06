package com.agileoracles.leave_portal_app.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record LeaveProcessingResponse(
        String authenticatedUser,
        String uploadedFileName,
        String leaveCategory,
        List<String> matchedKeywords,
        OffsetDateTime uploadTimestamp,
        String ociObjectName,
        String ociObjectId
) {
}
