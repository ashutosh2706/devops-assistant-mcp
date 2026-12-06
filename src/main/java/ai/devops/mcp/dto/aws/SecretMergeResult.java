package ai.devops.mcp.dto.aws;

import java.util.List;

public record SecretMergeResult(
    String mergedJson,
    List<String> addedKeys,
    List<String> updatedKeys
) {}
