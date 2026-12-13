package ai.devops.mcp.service;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ai.devops.mcp.Constants.AwsTool;
import ai.devops.mcp.client.AwsClientFactory;
import ai.devops.mcp.dto.aws.IamPolicyReference;
import ai.devops.mcp.dto.aws.IamPolicyResponse;
import ai.devops.mcp.dto.aws.IamRolePoliciesResponse;
import ai.devops.mcp.dto.aws.IamRolePolicyAttachmentResponse;
import ai.devops.mcp.util.InputSanitizer;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.AttachRolePolicyRequest;
import software.amazon.awssdk.services.iam.model.AttachedPolicy;
import software.amazon.awssdk.services.iam.model.CreatePolicyRequest;
import software.amazon.awssdk.services.iam.model.CreatePolicyVersionRequest;
import software.amazon.awssdk.services.iam.model.GetRoleRequest;
import software.amazon.awssdk.services.iam.model.GetPolicyRequest;
import software.amazon.awssdk.services.iam.model.GetPolicyVersionRequest;
import software.amazon.awssdk.services.iam.model.ListAttachedRolePoliciesRequest;
import software.amazon.awssdk.services.iam.model.ListPolicyVersionsRequest;
import software.amazon.awssdk.services.iam.model.NoSuchEntityException;
import software.amazon.awssdk.services.iam.model.Policy;
import software.amazon.awssdk.services.iam.model.PolicyVersion;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.DescribeSecretRequest;

@Service
public class AwsIamService {

    private static final String POLICY_VERSION = "2012-10-17";
    private static final String GET_SECRET_VALUE = "secretsmanager:GetSecretValue";
    private static final String LIST_SECRETS = "secretsmanager:ListSecrets";

    private final AwsClientFactory clientFactory;
    private final ObjectMapper objectMapper;
    private final InputSanitizer inputSanitizer;
    private final AwsAccountIdValidator accountIdValidator;

    public AwsIamService(
        AwsClientFactory clientFactory,
        ObjectMapper objectMapper,
        InputSanitizer inputSanitizer,
        AwsAccountIdValidator accountIdValidator
    ) {
        this.clientFactory = clientFactory;
        this.objectMapper = objectMapper;
        this.inputSanitizer = inputSanitizer;
        this.accountIdValidator = accountIdValidator;
    }

    public IamPolicyResponse createPolicy(
        String account,
        String policyName,
        String description,
        List<String> secrets
    ) {
        account = inputSanitizer.accountName(account);
        accountIdValidator.requireAccountId(account);
        policyName = inputSanitizer.policyName(policyName);
        description = inputSanitizer.policyDescription(description);
        IamClient iamClient = clientFactory.getIamClient(account, AwsTool.AWS_CREATE_IAM_POLICY);
        List<String> secretArns = resolveSecretArns(account, AwsTool.AWS_CREATE_IAM_POLICY, secrets);
        String policyDocument = createMasterPolicy(secretArns);

        var response = iamClient.createPolicy(
            CreatePolicyRequest.builder()
                .policyName(policyName)
                .description(description)
                .policyDocument(policyDocument)
                .build()
        );
        Policy policy = response.policy();
        accountIdValidator.validateArn(account, inputSanitizer.iamPolicyArn(policy.arn()));
        return new IamPolicyResponse(
            policy.policyName(),
            policy.arn(),
            secretArns,
            List.of(),
            "IAM policy created."
        );
    }

    public IamPolicyResponse updatePolicy(String account, String policyArn, List<String> secrets) {
        account = inputSanitizer.accountName(account);
        accountIdValidator.requireAccountId(account);
        String configuredAccount = account;
        policyArn = inputSanitizer.iamPolicyArn(policyArn);
        accountIdValidator.validateArn(account, policyArn);
        IamClient iamClient = clientFactory.getIamClient(account, AwsTool.AWS_UPDATE_IAM_POLICY);
        List<String> requestedArns = resolveSecretArns(account, AwsTool.AWS_UPDATE_IAM_POLICY, secrets);

        Policy policy;
        try {
            policy = iamClient.getPolicy(
                GetPolicyRequest.builder().policyArn(policyArn).build()
            ).policy();
        } catch (NoSuchEntityException exception) {
            throw new IllegalArgumentException("IAM policy was not found: " + policyArn, exception);
        }
        accountIdValidator.validateArn(account, inputSanitizer.iamPolicyArn(policy.arn()));

        PolicyVersion defaultVersion = iamClient.getPolicyVersion(
            GetPolicyVersionRequest.builder()
                .policyArn(policyArn)
                .versionId(policy.defaultVersionId())
                .build()
        ).policyVersion();

        JsonNode existingDocument = parsePolicyDocument(defaultVersion.document());
        Set<String> existingArns = new LinkedHashSet<>();
        collectResourceArns(existingDocument, existingArns);
        existingArns.forEach(arn -> accountIdValidator.validateArn(configuredAccount, arn));

        List<String> addedArns = requestedArns.stream()
            .filter(arn -> !existingArns.contains(arn))
            .toList();
        List<String> skippedArns = requestedArns.stream()
            .filter(existingArns::contains)
            .toList();

        boolean validStructure = isMasterPolicyStructure(existingDocument);
        if (addedArns.isEmpty() && validStructure) {
            return new IamPolicyResponse(
                policy.policyName(),
                policy.arn(),
                List.of(),
                skippedArns,
                "Update skipped: access to the requested secret path is already present."
            );
        }

        existingArns.addAll(addedArns);
        String policyDocument = createMasterPolicy(new ArrayList<>(existingArns));

        if (listPolicyVersions(iamClient, policyArn).size() >= 5) {
            throw new IllegalStateException(
                "IAM policy already has five versions; no version was changed."
            );
        }

        iamClient.createPolicyVersion(
            CreatePolicyVersionRequest.builder()
                .policyArn(policyArn)
                .policyDocument(policyDocument)
                .setAsDefault(true)
                .build()
        );

        String message = validStructure
            ? "IAM policy updated."
            : "IAM policy structure repaired and updated.";
        if (!skippedArns.isEmpty()) {
            message += " Already-present secret ARNs were skipped: " + String.join(", ", skippedArns) + ".";
        }
        return new IamPolicyResponse(
            policy.policyName(),
            policy.arn(),
            addedArns,
            skippedArns,
            message
        );
    }

    public IamRolePolicyAttachmentResponse attachPolicyToRole(
        String account,
        String roleIdentifier,
        String policyArn
    ) {
        account = inputSanitizer.accountName(account);
        accountIdValidator.requireAccountId(account);
        InputSanitizer.RoleIdentifier role = inputSanitizer.roleIdentifier(roleIdentifier);
        if (role.arn() != null) {
            accountIdValidator.validateArn(account, role.arn());
        }
        String sanitizedPolicyArn = inputSanitizer.iamPolicyArn(policyArn);
        accountIdValidator.validateArn(account, sanitizedPolicyArn);
        IamClient iamClient = clientFactory.getIamClient(
            account,
            AwsTool.AWS_ATTACH_IAM_ROLE_PERMISSION_POLICY
        );
        String roleArn = iamClient.getRole(
            GetRoleRequest.builder()
                .roleName(role.roleName())
                .build()
        ).role().arn();
        validateRoleArnMatch(
            role,
            accountIdValidator.validateArn(account, inputSanitizer.roleIdentifier(roleArn).arn())
        );
        Policy policy = getPolicy(iamClient, account, sanitizedPolicyArn);

        boolean alreadyAttached = listAttachedPolicies(iamClient, role.roleName()).stream()
            .anyMatch(attached -> sanitizedPolicyArn.equals(attached.policyArn()));
        if (alreadyAttached) {
            return new IamRolePolicyAttachmentResponse(
                account,
                role.roleName(),
                policy.policyName(),
                sanitizedPolicyArn,
                "Policy is already attached to the role."
            );
        }

        iamClient.attachRolePolicy(
            AttachRolePolicyRequest.builder()
                .roleName(role.roleName())
                .policyArn(sanitizedPolicyArn)
                .build()
        );
        return new IamRolePolicyAttachmentResponse(
            account,
            role.roleName(),
            policy.policyName(),
            sanitizedPolicyArn,
            "Policy attached to the role."
        );
    }

    public IamRolePoliciesResponse listSecretPoliciesAttachedToRole(
        String account,
        String roleIdentifier
    ) {
        account = inputSanitizer.accountName(account);
        accountIdValidator.requireAccountId(account);
        String configuredAccount = account;
        InputSanitizer.RoleIdentifier role = inputSanitizer.roleIdentifier(roleIdentifier);
        if (role.arn() != null) {
            accountIdValidator.validateArn(account, role.arn());
        }
        IamClient iamClient = clientFactory.getIamClient(
            account,
            AwsTool.AWS_FETCH_IAM_ROLE_PERMISSION_POLICY
        );
        String roleArn = iamClient.getRole(
            GetRoleRequest.builder()
                .roleName(role.roleName())
                .build()
        ).role().arn();
        validateRoleArnMatch(
            role,
            accountIdValidator.validateArn(account, inputSanitizer.roleIdentifier(roleArn).arn())
        );

        List<IamPolicyReference> policies = listAttachedPolicies(iamClient, role.roleName()).stream()
            .filter(policy -> policy.policyName() != null
                && policy.policyName().endsWith("-secret-policy"))
            .map(policy -> new IamPolicyReference(
                policy.policyName(),
                accountIdValidator.validateArn(
                    configuredAccount,
                    inputSanitizer.iamPolicyArn(policy.policyArn())
                )
            ))
            .toList();
        return new IamRolePoliciesResponse(account, role.roleName(), policies);
    }

    private List<String> resolveSecretArns(String account, AwsTool tool, List<String> secrets) {
        List<String> sanitizedSecrets = inputSanitizer.secretIdentifiers(secrets);
        LinkedHashSet<String> resolvedArns = new LinkedHashSet<>();
        SecretsManagerClient secretsClient = null;
        for (String secret : sanitizedSecrets) {
            if (secret.startsWith("arn:")) {
                resolvedArns.add(accountIdValidator.validateArn(
                    account,
                    inputSanitizer.secretArn(secret)
                ));
            } else {
                if (secretsClient == null) {
                    secretsClient = clientFactory.getSecretsManagerClient(account, tool);
                }
                var metadata = secretsClient.describeSecret(
                    DescribeSecretRequest.builder().secretId(secret).build()
                );
                resolvedArns.add(accountIdValidator.validateArn(
                    account,
                    inputSanitizer.secretArn(metadata.arn())
                ));
            }
        }
        return List.copyOf(resolvedArns);
    }

    private String createMasterPolicy(List<String> secretArns) {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("Version", POLICY_VERSION);
        ArrayNode statements = root.putArray("Statement");

        ObjectNode getSecretStatement = statements.addObject();
        getSecretStatement.put("Sid", "VisualEditor0");
        getSecretStatement.put("Effect", "Allow");
        getSecretStatement.put("Action", GET_SECRET_VALUE);
        ArrayNode resources = getSecretStatement.putArray("Resource");
        secretArns.forEach(resources::add);

        ObjectNode listSecretsStatement = statements.addObject();
        listSecretsStatement.put("Sid", "VisualEditor1");
        listSecretsStatement.put("Effect", "Allow");
        listSecretsStatement.put("Action", LIST_SECRETS);
        listSecretsStatement.put("Resource", "*");
        try {
            return inputSanitizer.policyDocument(objectMapper.writeValueAsString(root));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize IAM policy document.", exception);
        }
    }

    private JsonNode parsePolicyDocument(String document) {
        if (document == null || document.isBlank()) {
            throw new IllegalStateException("The existing IAM policy document is empty.");
        }
        try {
            String decodedDocument = document.stripLeading().startsWith("{")
                ? document
                : URLDecoder.decode(document, StandardCharsets.UTF_8);
            return objectMapper.readTree(decodedDocument);
        } catch (IllegalArgumentException | JsonProcessingException exception) {
            throw new IllegalStateException("The existing IAM policy document is not valid JSON.", exception);
        }
    }

    private boolean isMasterPolicyStructure(JsonNode root) {
        if (!root.isObject()
            || root.size() != 2
            || !POLICY_VERSION.equals(root.path("Version").asText())
            || !root.path("Statement").isArray()
            || root.path("Statement").size() != 2) {
            return false;
        }
        JsonNode getSecretStatement = root.path("Statement").get(0);
        JsonNode listSecretsStatement = root.path("Statement").get(1);
        JsonNode resources = getSecretStatement.path("Resource");
        if (getSecretStatement.size() != 4
            || listSecretsStatement.size() != 4
            || !"VisualEditor0".equals(getSecretStatement.path("Sid").asText())
            || !"Allow".equals(getSecretStatement.path("Effect").asText())
            || !GET_SECRET_VALUE.equals(getSecretStatement.path("Action").asText())
            || !resources.isArray()
            || resources.isEmpty()
            || !"VisualEditor1".equals(listSecretsStatement.path("Sid").asText())
            || !"Allow".equals(listSecretsStatement.path("Effect").asText())
            || !LIST_SECRETS.equals(listSecretsStatement.path("Action").asText())
            || !"*".equals(listSecretsStatement.path("Resource").asText())) {
            return false;
        }
        for (JsonNode resource : resources) {
            if (!resource.isTextual() || !resource.asText().startsWith("arn:")) {
                return false;
            }
        }
        return true;
    }

    private void collectResourceArns(JsonNode node, Set<String> arns) {
        if (node.isObject()) {
            node.fields().forEachRemaining(field -> {
                if ("Resource".equals(field.getKey())) {
                    collectArns(field.getValue(), arns);
                } else {
                    collectResourceArns(field.getValue(), arns);
                }
            });
        } else if (node.isArray()) {
            node.forEach(child -> collectResourceArns(child, arns));
        }
    }

    private void collectArns(JsonNode resource, Set<String> arns) {
        if (resource.isTextual()) {
            if (resource.asText().startsWith("arn:")) {
                arns.add(resource.asText());
            }
        } else if (resource.isArray()) {
            resource.forEach(child -> collectArns(child, arns));
        }
    }

    private List<PolicyVersion> listPolicyVersions(IamClient iamClient, String policyArn) {
        List<PolicyVersion> versions = new ArrayList<>();
        String marker = null;
        do {
            var request = ListPolicyVersionsRequest.builder().policyArn(policyArn);
            if (marker != null) {
                request.marker(marker);
            }
            var response = iamClient.listPolicyVersions(request.build());
            versions.addAll(response.versions());
            marker = Boolean.TRUE.equals(response.isTruncated()) ? response.marker() : null;
        } while (marker != null);
        return versions;
    }

    private List<AttachedPolicy> listAttachedPolicies(IamClient iamClient, String roleName) {
        List<AttachedPolicy> policies = new ArrayList<>();
        String marker = null;
        do {
            var request = ListAttachedRolePoliciesRequest.builder().roleName(roleName);
            if (marker != null) {
                request.marker(marker);
            }
            var response = iamClient.listAttachedRolePolicies(request.build());
            policies.addAll(response.attachedPolicies());
            marker = Boolean.TRUE.equals(response.isTruncated()) ? response.marker() : null;
        } while (marker != null);
        return policies;
    }

    private Policy getPolicy(IamClient iamClient, String account, String policyArn) {
        try {
            Policy policy = iamClient.getPolicy(
                GetPolicyRequest.builder().policyArn(policyArn).build()
            ).policy();
            accountIdValidator.validateArn(account, inputSanitizer.iamPolicyArn(policy.arn()));
            return policy;
        } catch (NoSuchEntityException exception) {
            throw new IllegalArgumentException("IAM policy was not found: " + policyArn, exception);
        }
    }

    private void validateRoleArnMatch(InputSanitizer.RoleIdentifier requestedRole, String actualRoleArn) {
        if (requestedRole.arn() != null && !requestedRole.arn().equals(actualRoleArn)) {
            throw new IllegalArgumentException(
                "The supplied role ARN does not identify a role in the selected AWS account."
            );
        }
    }
}
