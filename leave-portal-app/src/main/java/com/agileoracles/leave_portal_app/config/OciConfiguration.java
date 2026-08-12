package com.agileoracles.leave_portal_app.config;

import com.oracle.bmc.auth.ConfigFileAuthenticationDetailsProvider;
import com.oracle.bmc.objectstorage.ObjectStorage;
import com.oracle.bmc.objectstorage.ObjectStorageClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
@EnableConfigurationProperties({
                OciProperties.class,
        })
public class OciConfiguration {

    @Bean
    public ObjectStorage objectStorageClient(
            OciProperties properties
    ) throws IOException {

        validateProperties(properties);

        ConfigFileAuthenticationDetailsProvider provider =
                new ConfigFileAuthenticationDetailsProvider(
                        properties.getConfigFile(),
                        properties.getProfile()
                );

        return ObjectStorageClient.builder()
                .build(provider);
    }

    private void validateProperties(OciProperties properties) {
        if (properties.getConfigFile() == null
                || properties.getConfigFile().isBlank()) {
            throw new IllegalStateException(
                    "OCI config file path is not configured"
            );
        }

        if (properties.getBucketName() == null
                || properties.getBucketName().isBlank()) {
            throw new IllegalStateException(
                    "OCI bucket name is not configured"
            );
        }

        if (properties.getProfile() == null
                || properties.getProfile().isBlank()) {
            properties.setProfile("DEFAULT");
        }
    }
}