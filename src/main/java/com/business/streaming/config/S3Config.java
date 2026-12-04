package com.business.streaming.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.mediaconvert.MediaConvertClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
public class S3Config {

    @Bean(destroyMethod = "close")
    public S3Presigner s3Presigner(
            @Value("${spring.cloud.aws.region.static}") String region,
            @Value("${spring.cloud.aws.credentials.profile.name}") String profile) {

        return S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(
                        ProfileCredentialsProvider.create(profile))
                .build();
    }

    @Bean(destroyMethod = "close")
    public S3Client s3Client(
            @Value("${spring.cloud.aws.region.static}") String region,
            @Value("${spring.cloud.aws.credentials.profile.name}") String profile) {
        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(
                        ProfileCredentialsProvider.create(profile))
                .build();
    }

    @Bean(destroyMethod = "close")
    public MediaConvertClient mediaConvertClient(
            @Value("${spring.cloud.aws.region.static}") String region,
            @Value("${spring.cloud.aws.credentials.profile.name}") String profile) {
        return MediaConvertClient.builder()
                .region(Region.of(region))
                .credentialsProvider(ProfileCredentialsProvider.create(profile))
                .build();
    }
}
