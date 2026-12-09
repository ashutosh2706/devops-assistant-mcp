package ai.devops.mcp.dto.aws;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

public record FetchSecretKeyValueResponse(
    Map<String, JsonNode> values,
    List<String> missingKeys
) {}
