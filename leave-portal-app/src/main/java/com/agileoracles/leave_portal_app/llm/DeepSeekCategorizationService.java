package com.agileoracles.leave_portal_app.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class DeepSeekCategorizationService {

    private static final Set<String> ALLOWED_CATEGORIES =
            Set.of(
                    "Sick Leave",
                    "Annual Leave",
                    "Emergency Leave",
                    "Maternity Leave",
                    "Unpaid Leave",
                    "Other"
            );

    private final DeepSeekProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public DeepSeekCategorizationService(
            DeepSeekProperties properties
    ) {
        this.properties = properties;

        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();

        if (properties.getApiKey() == null
                || properties.getApiKey().isBlank()) {

            System.out.println(
                    "DeepSeek API key: NOT CONFIGURED"
            );

        } else {

            System.out.println(
                    "DeepSeek API key: CONFIGURED"
            );
        }
    }

    public String categorize(
            String reasonForLeave
    ) {

        validateReason(reasonForLeave);

        String prompt = buildPrompt(
                reasonForLeave
        );

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON
        );

        headers.setBearerAuth(
                properties.getApiKey()
        );

        Map<String, Object> requestBody =
                Map.of(
                        "model",
                        properties.getModel(),

                        "messages",
                        List.of(
                                Map.of(
                                        "role",
                                        "system",
                                        "content",
                                        """
                                        You classify employee leave requests.
        
                                        You must return exactly one of these categories:
        
                                        Sick Leave
                                        Annual Leave
                                        Emergency Leave
                                        Maternity Leave
                                        Unpaid Leave
                                        Other
        
                                        Return only the category name.
                                        Do not explain your answer.
                                        """
                                ),

                                Map.of(
                                        "role",
                                        "user",
                                        "content",
                                        prompt
                                )
                        ),

                        "max_tokens",
                        30
                );

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(
                        requestBody,
                        headers
                );

        String url =
                properties.getBaseUrl()
                        + "/chat/completions";

        ResponseEntity<String> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        request,
                        String.class
                );

        String category =
                extractCategory(
                        response.getBody()
                );

        return validateCategory(category);
    }

    private String buildPrompt(
            String reasonForLeave
    ) {

        return """
                Classify this leave reason into exactly one
                of the allowed categories.

                Leave reason:
                %s
                """.formatted(reasonForLeave);
    }

    private String extractCategory(
            String responseBody
    ) {

        if (responseBody == null
                || responseBody.isBlank()) {

            throw new IllegalStateException(
                    "DeepSeek returned an empty response"
            );
        }

        try {

            JsonNode root =
                    objectMapper.readTree(
                            responseBody
                    );

            JsonNode contentNode =
                    root.path("choices")
                            .path(0)
                            .path("message")
                            .path("content");

            if (contentNode.isMissingNode()
                    || contentNode.asText().isBlank()) {

                throw new IllegalStateException(
                        "DeepSeek response did not contain a category"
                );
            }

            return contentNode
                    .asText()
                    .trim();

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Could not read DeepSeek response",
                    exception
            );
        }
    }

    /*
     * STEP 12:
     * Validate the model response before saving it.
     */
    private String validateCategory(
            String category
    ) {

        if (category == null
                || category.isBlank()) {

            throw new IllegalStateException(
                    "DeepSeek returned an empty category"
            );
        }

        String cleanedCategory =
                category.trim();

        if (!ALLOWED_CATEGORIES.contains(
                cleanedCategory
        )) {

            throw new IllegalStateException(
                    "DeepSeek returned an unsupported category: "
                            + cleanedCategory
            );
        }

        return cleanedCategory;
    }

    private void validateReason(
            String reasonForLeave
    ) {

        if (reasonForLeave == null
                || reasonForLeave.isBlank()) {

            throw new IllegalArgumentException(
                    "Reason for leave is required for AI categorization"
            );
        }
    }
}