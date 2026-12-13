package ai.devops.mcp.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ai.devops.mcp.Constants.AwsSecretStatus;
import ai.devops.mcp.Constants.AwsTool;
import ai.devops.mcp.client.AwsClientFactory;
import ai.devops.mcp.dto.aws.CreateSecretResponse;
import ai.devops.mcp.dto.aws.FetchSecretKeyValueResponse;
import ai.devops.mcp.dto.aws.SecretMergeResult;
import ai.devops.mcp.dto.aws.SecretMetadata;
import ai.devops.mcp.dto.aws.SecretsListResponse;
import ai.devops.mcp.dto.aws.UpdateSecretResponse;
import ai.devops.mcp.exceptions.SecretAlreadyExistsException;
import ai.devops.mcp.exceptions.SecretUpdateLockTimeoutException;
import ai.devops.mcp.util.InputSanitizer;
import ai.devops.mcp.util.SecretJsonMerger;
import ai.devops.mcp.util.SecretJsonValidator;
import ai.devops.mcp.util.UpdateLock;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.CreateSecretRequest;
import software.amazon.awssdk.services.secretsmanager.model.DescribeSecretRequest;
import software.amazon.awssdk.services.secretsmanager.model.DescribeSecretResponse;
import software.amazon.awssdk.services.secretsmanager.model.Filter;
import software.amazon.awssdk.services.secretsmanager.model.FilterNameStringType;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;
import software.amazon.awssdk.services.secretsmanager.model.ListSecretsResponse;
import software.amazon.awssdk.services.secretsmanager.model.PutSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.PutSecretValueResponse;
import software.amazon.awssdk.services.secretsmanager.model.ResourceExistsException;
import software.amazon.awssdk.services.secretsmanager.model.ResourceNotFoundException;

@Service
public class AwsSecretsManagerService {
    
    private final AwsClientFactory clientFactory;
    private final UpdateLock updateLock;
    private final SecretJsonMerger secretJsonMerger;
    private final SecretJsonValidator secretJsonValidator;
    private final InputSanitizer inputSanitizer;
    private final AwsAccountIdValidator accountIdValidator;

    private final ObjectMapper objectMapper;

    public AwsSecretsManagerService(
        AwsClientFactory clientFactory, 
        UpdateLock updateLock, 
        SecretJsonMerger secretJsonMerger,
        SecretJsonValidator secretJsonValidator,
        InputSanitizer inputSanitizer,
        AwsAccountIdValidator accountIdValidator,
        ObjectMapper objectMapper
    ) {
        this.clientFactory = clientFactory;
        this.updateLock = updateLock;
        this.secretJsonMerger = secretJsonMerger;
        this.secretJsonValidator = secretJsonValidator;
        this.inputSanitizer = inputSanitizer;
        this.accountIdValidator = accountIdValidator;
        this.objectMapper = objectMapper;
    }

    // this will return all secrets. use paginated response
    public SecretsListResponse listSecrets(String account, Integer pageSize, String nextToken, String namePrefix) {
        accountIdValidator.requireAccountId(account);

        // Default page size = 20
        int size = pageSize == null ? 20 : pageSize;

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        SecretsManagerClient client = clientFactory.getSecretsManagerClient(account, AwsTool.AWS_LIST_SECRETS);
        var requestBuilder = software.amazon.awssdk.services
                .secretsmanager.model.ListSecretsRequest.builder()
                .maxResults(size);

        // nextToken for paginated response
        if (nextToken != null && !nextToken.isBlank()) {
            requestBuilder.nextToken(nextToken);
        }

        // namePrefix for wildcard matching of secret path
        if (namePrefix != null && !namePrefix.isBlank()) {
            requestBuilder.filters(
                    Filter.builder()
                            .key(FilterNameStringType.NAME)
                            .values(namePrefix)
                            .build()
            );
        }
        
        ListSecretsResponse awsResponse = client.listSecrets(requestBuilder.build());

        List<SecretMetadata> secrets = awsResponse.secretList().stream().map(
            secret -> new SecretMetadata(
                        account,
                        secret.name(),
                        accountIdValidator.validateArn(
                            account,
                            inputSanitizer.secretArn(secret.arn())
                        ),
                        secret.description(),
                        secret.kmsKeyId(),
                        secret.rotationEnabled(),
                        secret.createdDate(),
                        secret.lastChangedDate(),
                        secret.lastAccessedDate(),
                        AwsSecretStatus.FOUND
                    )
            )
        .toList();

        String responseToken = awsResponse.nextToken();
        return new SecretsListResponse(
            secrets,
            responseToken,
            responseToken != null && !responseToken.isBlank()
        );
    }

    
    public SecretMetadata getSecretMetadata(String account, String secretId) {
        accountIdValidator.requireAccountId(account);
        secretId = validateSecretIdentifier(account, secretId);
        SecretsManagerClient client = clientFactory
            .getSecretsManagerClient(account, AwsTool.AWS_GET_SECRET_METADATA);

        try {
            DescribeSecretResponse response =
            client.describeSecret(
                DescribeSecretRequest.builder()
                    .secretId(secretId)
                    .build()
            );

            String secretArn = accountIdValidator.validateArn(
                account,
                inputSanitizer.secretArn(response.arn())
            );
            return new SecretMetadata(
                account,
                response.name(),
                secretArn,
                response.description(),
                response.kmsKeyId(),
                response.rotationEnabled(),
                response.createdDate(),
                response.lastChangedDate(),
                response.lastAccessedDate(),
                AwsSecretStatus.FOUND
            );

        } catch (ResourceNotFoundException e) {
            return new SecretMetadata(
                account,
                secretId,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                AwsSecretStatus.NOT_FOUND
            );
        }
    }

    private void validateSecretId(String secretId) {
        if (secretId == null || secretId.isBlank()) {
            throw new IllegalArgumentException(
                "Secret ID must not be empty");
        }

        if (secretId.length() > 512) {
            throw new IllegalArgumentException(
                "Secret name exceeds maximum length of 512 characters"
            );
        }
    }

    public UpdateSecretResponse updateSecret(String account, String secretId, String incomingJson) 
        throws SecretUpdateLockTimeoutException, InterruptedException, JsonProcessingException {
        accountIdValidator.requireAccountId(account);
        secretId = validateSecretIdentifier(account, secretId);
        SecretsManagerClient client = clientFactory.getSecretsManagerClient(account, AwsTool.AWS_UPDATE_SECRET);

        DescribeSecretResponse description =
            client.describeSecret(
                DescribeSecretRequest.builder()
                    .secretId(secretId)
                    .build()
            );
        
        String sanitizedIncomingJson = objectMapper.writeValueAsString(
            secretJsonValidator.validateAndSanitize(incomingJson)
        );
        
        String secretArn = accountIdValidator.validateArn(
            account,
            inputSanitizer.secretArn(description.arn())
        );
        var lockKey = account + ":" + secretArn;
        return updateLock.execute(lockKey, () -> performUpdate(
            client, 
            account, 
            secretArn, 
            sanitizedIncomingJson
        )); 
    }

    private UpdateSecretResponse performUpdate(SecretsManagerClient client, String account, String arn, String incomingJson) {
        GetSecretValueResponse current =
            client.getSecretValue(
                GetSecretValueRequest.builder()
                    .secretId(arn)
                    .versionStage("AWSCURRENT")
                    .build()
            );

        accountIdValidator.validateArn(account, inputSanitizer.secretArn(current.arn()));
        if (current.secretString() == null) {
            throw new IllegalStateException("Secret does not contain a SecretString value");
        }
        
        SecretMergeResult mergeResult = secretJsonMerger.merge(current.secretString(), incomingJson);
        
        PutSecretValueResponse updated =
            client.putSecretValue(
                PutSecretValueRequest.builder()
                    .secretId(arn)
                    .secretString(mergeResult.mergedJson())
                    .clientRequestToken(UUID.randomUUID().toString())   // clientRequestToken makes the same write idempotent
                    .build()
            );
        accountIdValidator.validateArn(account, inputSanitizer.secretArn(updated.arn()));
        
        return new UpdateSecretResponse(
            account,
            arn,
            updated.versionId(),
            mergeResult.addedKeys(),
            mergeResult.updatedKeys(),
            AwsSecretStatus.UPDATED
        );
    }   


    public CreateSecretResponse createSecret(String account, String secretName, String description, String secretJson) 
        throws JsonProcessingException {
        accountIdValidator.requireAccountId(account);
        validateSecretId(secretName);

        if (!secretName.matches("^[a-zA-Z0-9/_+=.@-]+$")) {
            throw new IllegalArgumentException(
                "Secret name contains unsupported characters"
            );
        }

        ObjectNode validatedJson = secretJsonValidator.validateAndSanitize(secretJson);
        String sanitizedJson = objectMapper.writeValueAsString(validatedJson);

        SecretsManagerClient client = clientFactory.getSecretsManagerClient(
            account,
            AwsTool.AWS_CREATE_SECRET
        );

        CreateSecretRequest.Builder requestBuilder = CreateSecretRequest.builder()
            .name(secretName)
            .secretString(sanitizedJson);
        
        if (description != null && !description.isBlank()) {
            requestBuilder.description(description);
        }

        try {
            software.amazon.awssdk.services.secretsmanager.model.CreateSecretResponse response =
            client.createSecret(requestBuilder.build());
            String secretArn = accountIdValidator.validateArn(
                account,
                inputSanitizer.secretArn(response.arn())
            );

            return new CreateSecretResponse(
                account,
                response.name(),
                secretArn,
                response.versionId(),
                AwsSecretStatus.CREATED,
                Instant.now()
            );
        } catch (ResourceExistsException e) {
             throw new SecretAlreadyExistsException("Secret already exists: " + secretName);
        }
    }

    public FetchSecretKeyValueResponse fetchSecretKeyValue(
        String account,
        String secretId,
        List<String> requestedKeys
    ) throws JsonProcessingException {

        accountIdValidator.requireAccountId(account);
        secretId = validateSecretIdentifier(account, secretId);
        validateRequest(secretId, requestedKeys);
        SecretsManagerClient client = clientFactory.getSecretsManagerClient(account, AwsTool.AWS_FETCH_SECRET_KEY_VALUE);
        String secretArn = resolveSecretArn(client, account, secretId);

        GetSecretValueResponse awsResponse =
            client.getSecretValue(
                GetSecretValueRequest.builder()
                    .secretId(secretArn)
                    .versionStage("AWSCURRENT")
                    .build()
            );
        accountIdValidator.validateArn(
            account,
            inputSanitizer.secretArn(awsResponse.arn())
        );
        
        String secretJson = awsResponse.secretString();

        if (secretJson == null || secretJson.isBlank()) {
            throw new IllegalStateException(
                "Secret does not contain a valid SecretString"
            );
        }

        JsonNode root = objectMapper.readTree(secretJson);
        if (!(root instanceof ObjectNode secretObject)) {
            throw new IllegalStateException("Secret value must be a JSON object");
        }

        Map<String, JsonNode> foundKeys = new LinkedHashMap<>();
        List<String> missingKeys = new ArrayList<>();
        Set<String> uniqueRequestedKeys = new LinkedHashSet<>(requestedKeys);

        uniqueRequestedKeys.stream().forEach(key -> {
            if (secretObject.has(key)) {
                foundKeys.put(key, secretObject.get(key));
            } else {
                missingKeys.add(key);
            }
        });

        return new FetchSecretKeyValueResponse(foundKeys, missingKeys);
    }

    private String validateSecretIdentifier(String account, String secretId) {
        String identifier = inputSanitizer.secretIdentifier(secretId);
        return identifier.startsWith("arn:")
            ? accountIdValidator.validateArn(account, inputSanitizer.secretArn(identifier))
            : identifier;
    }

    private String resolveSecretArn(
        SecretsManagerClient client,
        String account,
        String secretId
    ) {
        if (secretId.startsWith("arn:")) {
            return accountIdValidator.validateArn(account, inputSanitizer.secretArn(secretId));
        }
        var metadata = client.describeSecret(
            DescribeSecretRequest.builder().secretId(secretId).build()
        );
        return accountIdValidator.validateArn(
            account,
            inputSanitizer.secretArn(metadata.arn())
        );
    }


    private void validateRequest(String secretId, List<String> requestedKeys) {

        if (secretId == null || secretId.isBlank()) {
            throw new IllegalArgumentException(
                "Secret ID is required"
            );
        }

        if (requestedKeys == null || requestedKeys.isEmpty()) {
            throw new IllegalArgumentException(
                "At least one key must be provided"
            );
        }

        if (requestedKeys.size() > 50) {
            throw new IllegalArgumentException(
                "Maximum 50 keys can be requested at once"
            );
        }

        if (requestedKeys.stream().anyMatch(
                key -> key == null || key.isBlank())) {
            throw new IllegalArgumentException(
                "Requested keys cannot be null or blank"
            );
        }
    }
}
