package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.model.CategorizationResult;
import com.agileoracles.leave_portal_app.model.LeaveCategory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class LeaveCategorizationService {

    private final Map<LeaveCategory, List<String>> categoryKeywords =
            new LinkedHashMap<>();

    public LeaveCategorizationService() {
        categoryKeywords.put(
                LeaveCategory.SICK_LEAVE,
                List.of("doctor", "hospital", "fever", "surgery")
        );

        categoryKeywords.put(
                LeaveCategory.ANNUAL_LEAVE,
                List.of("vacation", "holiday", "family")
        );

        categoryKeywords.put(
                LeaveCategory.EMERGENCY_LEAVE,
                List.of("emergency", "urgent")
        );

        categoryKeywords.put(
                LeaveCategory.MATERNITY_LEAVE,
                List.of("maternity", "childbirth")
        );

        categoryKeywords.put(
                LeaveCategory.UNPAID_LEAVE,
                List.of("unpaid")
        );
    }

    public CategorizationResult categorize(String content) {
        String normalizedContent = content.toLowerCase(Locale.ROOT);

        LeaveCategory selectedCategory = LeaveCategory.OTHER;
        List<String> selectedMatches = List.of();

        int highestMatchCount = 0;

        for (Map.Entry<LeaveCategory, List<String>> entry
                : categoryKeywords.entrySet()) {

            List<String> matches = findMatchingKeywords(
                    normalizedContent,
                    entry.getValue()
            );

            if (matches.size() > highestMatchCount) {
                highestMatchCount = matches.size();
                selectedCategory = entry.getKey();
                selectedMatches = matches;
            }
        }

        return new CategorizationResult(
                selectedCategory,
                selectedMatches
        );
    }

    private List<String> findMatchingKeywords(
            String content,
            List<String> keywords
    ) {
        List<String> matches = new ArrayList<>();

        for (String keyword : keywords) {
            if (content.contains(keyword)) {
                matches.add(keyword);
            }
        }

        return List.copyOf(matches);
    }
}