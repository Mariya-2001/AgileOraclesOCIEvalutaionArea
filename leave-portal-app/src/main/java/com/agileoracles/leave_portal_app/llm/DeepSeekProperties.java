package com.agileoracles.leave_portal_app.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "llm")
public class DeepSeekProperties {

    private String apiKey;
    private String baseUrl;
    private String model;
    private long jobDelay = 60000;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public long getJobDelay() {
        return jobDelay;
    }

    public void setJobDelay(long jobDelay) {
        this.jobDelay = jobDelay;
    }
}