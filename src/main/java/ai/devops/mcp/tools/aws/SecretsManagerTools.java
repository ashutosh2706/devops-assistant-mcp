package ai.devops.mcp.tools.aws;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.mcp.annotations.AwsToolAudit;
import ai.devops.mcp.dto.aws.CreateSecretResponse;
import ai.devops.mcp.dto.aws.FetchSecretKeyValueResponse;
import ai.devops.mcp.dto.aws.SecretMetadata;
import ai.devops.mcp.dto.aws.SecretsListResponse;
import ai.devops.mcp.dto.aws.UpdateSecretResponse;
import ai.devops.mcp.service.AwsSecretsManagerService;

@Component
public class SecretsManagerTools {
    
    private final AwsSecretsManagerService secretsManagerService;

    public SecretsManagerTools(AwsSecretsManagerService secretsManagerService) {
        this.secretsManagerService = secretsManagerService;
    }

    /*
    @Tool(
        name = "aws_list_secrets", 
        description = """
            List secrets from a given AWS account.
            Supports pagination and optional secret name prefix filtering.
            Does not retrieve secret values, only the secret metadata is returned.
            """
    )
    */
    @AwsToolAudit(toolName = "aws_list_secrets")
    public SecretsListResponse awsListSecrets(
        @ToolParam(description = "Configured AWS account name")
        String account,
        @ToolParam(description = "Page size, between 1 and 100")
        Integer pageSize,
        @ToolParam(description = "Continuation token from previous response", required = false)
        String nextToken,
        @ToolParam(description = "Optional secret name prefix", required = false)
        String namePrefix
    ) {
        return secretsManagerService.listSecrets(
                account,
                pageSize,
                nextToken,
                namePrefix
        );
    }

    @Tool(
        name = "aws_get_secret_metadata", 
        description = """
            Retrieves metadata for an AWS Secrets Manager secret.
            Accepts either a secret name/path or a complete secret ARN.
            This tool can be used to check if the given secret path/arn exists on 
            aws secrets manager and is valid.
            Does not retrieve or expose the actual secret value.
            """
    )
    @AwsToolAudit(toolName = "AWS_GET_SECRET_METADATA")
    public SecretMetadata awsGetSecretMetadata(
        @ToolParam(description = "Configured AWS account name")
        String account,
        @ToolParam(description = "Secret name/path or complete secret ARN")
        String secretId
    ) {

        return secretsManagerService.getSecretMetadata(account, secretId);
    }

    @Tool(
        name = "aws_update_secret", 
        description = """
            Adds or updates key-value pairs in an existing AWS Secrets Manager secret.
            Accepts a valid JSON object as a string.
            Existing keys are updated; new keys are added.
            Existing keys not included in the input are preserved.
            This tool will never return actual secret values.
            """
    )
    @AwsToolAudit(toolName = "AWS_UPDATE_SECRET")
    public UpdateSecretResponse awsUpdateSecret(
        @ToolParam(description = "Configured AWS account name")
        String account,
        @ToolParam(description = "Secret name/path or complete secret ARN")
        String secretId,
        @ToolParam(description = """
                JSON object containing the key-value pairs to add or update.
                Example: {\"user\":\"john\",\"pass\":123}
                """)
        String secretJson
    ) throws Exception {

        return secretsManagerService.updateSecret(account, secretId, secretJson);
    }


    @Tool(
        name = "aws_create_secret", 
        description = """
            Creates a new secret in AWS Secrets Manager.
            Accepts a secret name/path and initial JSON key-value data.
            The secret must not already exist. Throws an exception if given secret name/path 
            already exists on AWS Secrets Manager.
            Returns secret metadata only, never secret values.
            """
    )
    @AwsToolAudit(toolName = "AWS_CREATE_SECRET")
    public CreateSecretResponse awsCreateSecret(
        @ToolParam(description = "Configured AWS account name")
        String account,
        @ToolParam(description = "New secret name, e.g. /dev/payment-service/database")
        String secretName,
        @ToolParam(description = "Mandatory description of the secret")
        String description,
        @ToolParam(description = """
                Initial secret data as a valid JSON object string.
                Example: {\"user\":\"john\",\"pass\":123}
                """)
        String secretJson
    ) throws Exception {

        return secretsManagerService.createSecret(account, secretName, description, secretJson);
    }

    @Tool(
        name = "aws_fetch_secret_key_value", 
        description = """
            Retrieves specific key-value pairs from an AWS Secrets Manager secret.
            Requires an account name, secret name or ARN, and a list of keys.
            Only requested keys are returned.
            Keys that do not exist are returned in the missingKeys list.
            """
    )
    @AwsToolAudit(toolName = "AWS_FETCH_SECRET_KEY_VALUE")
    public FetchSecretKeyValueResponse awsfetchSecretKeyValue(
        @ToolParam(description = "Configured AWS account name")
        String account,
        @ToolParam(description = "Secret name/path or complete ARN")
        String secretId,
        @ToolParam(description = "List of JSON keys to retrieve")
        List<String> keys
    ) throws Exception {

        return secretsManagerService.fetchSecretKeyValue(account, secretId, keys);
    }

}
