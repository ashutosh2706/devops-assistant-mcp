package com.spring.ai.devops.assistant.jenkins.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "config.jenkins")
public record JenkinsConfig(
    String url,
    String username,
    String token
) {}