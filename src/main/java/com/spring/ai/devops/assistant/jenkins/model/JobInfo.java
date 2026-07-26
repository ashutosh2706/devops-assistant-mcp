package com.spring.ai.devops.assistant.jenkins.model;

public record JobInfo(
    String name,
    String description,
    String url,
    Integer firstBuildNumber,
    Integer lastBuildNumber,
    HealthReport healthReport,
    Integer lastCompletedBuildNumber,
    Integer lastFailedBuildNumber,
    Integer lastStableBuildNumber,
    Integer lastSuccessfulBuildNumber,
    Integer lastUnstableBuildNumber,
    Integer lastUnSuccessfulBuildNumber,
    Integer nextBuildNumber,
    Boolean disabled,
    Boolean inQueue
) {}
