package ai.devops.mcp;

public final class Constants {

    public static final int MAX_LOG_CHUNK_SIZE = 10 * 1024; // 10 KiB

    public enum AwsTool {
        AWS_LIST_SECRETS,
        AWS_GET_SECRET_METADATA,
        AWS_CREATE_SECRET,
        AWS_UPDATE_SECRET,
        AWS_FETCH_SECRET_KEY_VALUE,
        AWS_CREATE_IAM_POLICY,
        AWS_UPDATE_IAM_POLICY,
        AWS_ATTACH_IAM_ROLE_PERMISSION_POLICY,
        AWS_FETCH_IAM_ROLE_PERMISSION_POLICY
    }

    public enum AwsAuditResult {
        SUCCESS,
        FAILURE,
        GOVERNANCE_DENIED
    }

    public enum AwsSecretStatus {
        FOUND,
        NOT_FOUND,
        UPDATED,
        CREATED
    }

}
