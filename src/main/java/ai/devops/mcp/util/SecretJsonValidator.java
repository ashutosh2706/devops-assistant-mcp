package ai.devops.mcp.util;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ai.devops.mcp.exceptions.SecretJsonValidationException;

@Component
public class SecretJsonValidator {

    private static final int MAX_JSON_SIZE = 64 * 1024;
    private static final int MAX_NESTING_DEPTH = 10;
    private static final int MAX_PROPERTIES = 100;

    private final ObjectMapper objectMapper;

    public SecretJsonValidator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ObjectNode validateAndSanitize(String json) {

        if (json == null || json.isBlank()) {
            throw new SecretJsonValidationException(
                "Secret JSON must not be empty");
        }

        if (json.length() > MAX_JSON_SIZE) {
            throw new SecretJsonValidationException(
                "Secret JSON exceeds maximum allowed size");
        }

        try {
            JsonNode root = objectMapper.readTree(json);

            if (!(root instanceof ObjectNode objectNode)) {
                throw new SecretJsonValidationException(
                    "Secret JSON must be a JSON object");
            }

            if (objectNode.isEmpty()) {
                throw new SecretJsonValidationException(
                    "Secret JSON must contain at least one property");
            }

            validateObject(objectNode, 1);

            return objectNode;

        } catch (JsonProcessingException ex) {
            throw new SecretJsonValidationException(
                "Invalid JSON format", ex);
        }
    }

    private void validateObject(
            ObjectNode objectNode,
            int depth) {

        if (depth > MAX_NESTING_DEPTH) {
            throw new SecretJsonValidationException(
                "Maximum JSON nesting depth exceeded");
        }

        if (objectNode.size() > MAX_PROPERTIES) {
            throw new SecretJsonValidationException(
                "Maximum number of JSON properties exceeded");
        }

        objectNode.fields().forEachRemaining(entry -> {

            String key = entry.getKey();
            JsonNode value = entry.getValue();

            if (key == null || key.isBlank()) {
                throw new SecretJsonValidationException(
                    "JSON property name must not be empty");
            }

            if (value.isObject()) {
                validateObject((ObjectNode) value, depth + 1);
            }

            if (value.isArray()) {
                validateArray((ArrayNode) value, depth + 1);
            }
        });
    }

    private void validateArray(
            ArrayNode arrayNode,
            int depth) {

        if (depth > MAX_NESTING_DEPTH) {
            throw new SecretJsonValidationException(
                "Maximum JSON nesting depth exceeded");
        }

        for (JsonNode element : arrayNode) {

            if (element.isObject()) {
                validateObject((ObjectNode) element, depth + 1);
            }

            if (element.isArray()) {
                validateArray((ArrayNode) element, depth + 1);
            }
        }
    }
}