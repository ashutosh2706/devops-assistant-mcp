package ai.devops.mcp.util;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ai.devops.mcp.dto.aws.SecretMergeResult;

/**
 * :: Merge strategy for Secrets JSON ::
 * Existing secret JSON is an object.
 * Incoming JSON must also be an object.
 * Only top-level properties are merged.
 * Existing properties not included in the incoming JSON are preserved.
 * Incoming properties overwrite existing properties.
 * JSON null is treated as a value, not as a delete instruction.
 * Nested objects are replaced as a whole, not recursively merged.
 */

@Component
public class SecretJsonMerger {
    
    private final ObjectMapper objectMapper;

    public SecretJsonMerger(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }


    public SecretMergeResult merge(String existingJson, String incomingJson) {

        try {
            JsonNode existingNode = objectMapper.readTree(existingJson);
            JsonNode incomingNode = objectMapper.readTree(incomingJson);
            if (!(existingNode instanceof ObjectNode existing)) {
                throw new IllegalArgumentException(
                    "Existing secret must be a JSON object");
            }

            if (!(incomingNode instanceof ObjectNode incoming)) {
                throw new IllegalArgumentException(
                    "Provided secret must be a JSON object");
            }

            List<String> addedKeys = new ArrayList<>();
            List<String> updatedKeys = new ArrayList<>();

            incoming.fieldNames().forEachRemaining(key -> {
                if (existing.has(key)) {
                    updatedKeys.add(key);
                } else {
                    addedKeys.add(key);
                }
            });

            // WARNING:  shallow merge, entire node will be replaced
            existing.setAll(incoming);
            
            String mergedJson = objectMapper.writeValueAsString(existing);

            return new SecretMergeResult(mergedJson, addedKeys, updatedKeys);

        } catch (JsonProcessingException  ex) {
             throw new IllegalArgumentException("Invalid JSON supplied for secret update", ex);
        }
    }
}
