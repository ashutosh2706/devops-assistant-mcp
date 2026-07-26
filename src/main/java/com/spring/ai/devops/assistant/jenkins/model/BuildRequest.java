package com.spring.ai.devops.assistant.jenkins.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BuildRequest(
    @NotNull(message = "Job can't be null")
    @NotBlank(message = "Job can't be blank")
    String job,
    @Min(value = 1, message = "Build number must greater than 0")
    Integer buildNumber
) {}
