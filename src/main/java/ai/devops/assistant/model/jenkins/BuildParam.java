package ai.devops.assistant.model.jenkins;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BuildParam(
    String type,
    @NotNull(message = "parameter [name] can't be null")
    @NotBlank(message = "parameter [name] can't be blank")
    String name,
    @NotNull(message = "parameter [value] can't be null")
    String value,
    String description
) {}
