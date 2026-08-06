package com.agileoracles.leave_portal_app.model;

import java.util.List;

/** A Java record is a compact class intended mainly to hold data. **/
public record CategorizationResult(
        LeaveCategory category,
        List<String> matchedKeywords
) {
}