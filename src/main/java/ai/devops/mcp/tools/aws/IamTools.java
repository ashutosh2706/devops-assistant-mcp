package ai.devops.mcp.tools.aws;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.mcp.annotations.AwsToolAudit;
import ai.devops.mcp.dto.aws.IamPolicyResponse;
import ai.devops.mcp.dto.aws.IamRolePoliciesResponse;
import ai.devops.mcp.dto.aws.IamRolePolicyAttachmentResponse;
import ai.devops.mcp.service.AwsIamService;

@Component
public class IamTools {

    private final AwsIamService iamService;

    public IamTools(AwsIamService iamService) {
        this.iamService = iamService;
    }

    @Tool(
        name = "aws_create_iam_policy",
        description = """
            Creates an IAM customer-managed policy granting the Secrets Manager
            permissions for the supplied secrets. Secret inputs may be ARNs or names/paths.
            """
    )
    @AwsToolAudit(toolName = "AWS_CREATE_IAM_POLICY")
    public IamPolicyResponse awsCreateIamPolicy(
        @ToolParam(description = "Configured AWS account name") String account,
        @ToolParam(description = "Name for the new IAM policy") String policyName,
        @ToolParam(description = "Mandatory description for the new IAM policy", required = true)
        String description,
        @ToolParam(description = "Secret ARNs or secret names/paths to grant access to") List<String> secrets
    ) {
        return iamService.createPolicy(account, policyName, description, secrets);
    }

    @Tool(
        name = "aws_update_iam_policy",
        description = """
            Adds access to secrets in an existing IAM policy identified by its policy ARN.
            Secret inputs may be ARNs or names/paths. Existing secret ARNs are preserved.
            """
    )
    @AwsToolAudit(toolName = "AWS_UPDATE_IAM_POLICY")
    public IamPolicyResponse awsUpdateIamPolicy(
        @ToolParam(description = "Configured AWS account name") String account,
        @ToolParam(description = "ARN of the IAM policy to update") String policyArn,
        @ToolParam(description = "Secret ARNs or secret names/paths to add") List<String> secrets
    ) {
        return iamService.updatePolicy(account, policyArn, secrets);
    }

    @Tool(
        name = "aws_attach_iam_role_permission_policy",
        description = """
            Attaches an existing IAM policy to an existing IAM role. The role may be
            identified by name or ARN. An already-attached policy is reported as successful.
            """
    )
    @AwsToolAudit(toolName = "AWS_ATTACH_IAM_ROLE_PERMISSION_POLICY")
    public IamRolePolicyAttachmentResponse awsAttachIamRolePermissionPolicy(
        @ToolParam(description = "Configured AWS account name") String account,
        @ToolParam(description = "IAM role name or ARN") String roleIdentifier,
        @ToolParam(description = "ARN of the IAM policy to attach") String policyArn
    ) {
        return iamService.attachPolicyToRole(account, roleIdentifier, policyArn);
    }

    @Tool(
        name = "aws_fetch_iam_role_permission_policy",
        description = """
            Lists secret policies attached to the supplied IAM role (name or ARN) whose names end in
            `-secret-policy`. Returns policy names and ARNs only.
            """
    )
    @AwsToolAudit(toolName = "AWS_FETCH_IAM_ROLE_PERMISSION_POLICY")
    public IamRolePoliciesResponse awsFetchIamRolePermissionPolicy(
        @ToolParam(description = "Configured AWS account name") String account,
        @ToolParam(description = "IAM role name or ARN") String roleIdentifier
    ) {
        return iamService.listSecretPoliciesAttachedToRole(account, roleIdentifier);
    }
}
