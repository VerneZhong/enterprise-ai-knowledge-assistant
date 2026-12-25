package com.verne.knowledge.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

import java.net.URI;

/**
 * S3Client 配置 S3StorageConfig
 *
 * @author Verne
 * @since 2026-12-25
 */
@Configuration
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "s3")
public class S3StorageConfig {
    @Bean
    public S3Client s3Client(
            @Value("${app.storage.s3.region}") String region,
            @Value("${app.storage.s3.endpoint-override:}") String endpointOverride,
            @Value("${app.storage.s3.path-style-access:false}") boolean pathStyleAccess
    ) {
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .forcePathStyle(pathStyleAccess);

        if (StringUtils.hasText(endpointOverride)) {
            builder.endpointOverride(URI.create(endpointOverride));
        }

        return builder.build();
    }
}
