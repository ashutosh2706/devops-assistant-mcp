package ai.devops.mcp.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class InputSanitizer {

    private static final Pattern ACCOUNT_NAME =
        Pattern.compile("^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$");
    private static final Pattern POLICY_NAME =
        Pattern.compile("^[A-Za-z0-9+=,.@_-]{1,128}$");
    private static final Pattern IAM_POLICY_ARN =
        Pattern.compile("^arn:[a-z0-9-]+:iam::(?:[0-9]{12}|aws):policy/(?:[A-Za-z0-9+=,.@_-]+/)*[A-Za-z0-9+=,.@_-]{1,128}$");
    private static final Pattern SECRET_ARN =
        Pattern.compile("^arn:[a-z0-9-]+:secretsmanager:[a-z0-9-]+:[0-9]{12}:secret:[A-Za-z0-9/_+=.@-]{1,512}$");
    private static final Pattern SECRET_PATH =
        Pattern.compile("^[A-Za-z0-9/_+=.@-]{1,512}$");
    private static final Pattern ROLE_NAME =
        Pattern.compile("^[A-Za-z0-9+=,.@_-]{1,64}$");
    private static final Pattern ROLE_ARN =
        Pattern.compile("^arn:([a-z0-9-]+):iam::([0-9]{12}):role/((?:[A-Za-z0-9+=,.@_-]+/)*)([A-Za-z0-9+=,.@_-]{1,64})$");
    private static final int MAX_SECRET_INPUTS = 100;
    private static final int MAX_POLICY_DOCUMENT_SIZE = 6 * 1024;
    private static final int MAX_AUDIT_VALUE_LENGTH = 256;

    public String accountName(String value) {
        String account = required(value, "AWS account name", 64);
        if (!ACCOUNT_NAME.matcher(account).matches()) {
            throw new IllegalArgumentException("AWS account name contains invalid characters.");
        }
        return account;
    }

    public String policyName(String value) {
        String name = required(value, "IAM policy name", 128);
        if (!POLICY_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("IAM policy name contains invalid characters.");
        }
        return name;
    }

    public String policyDescription(String value) {
        String description = required(value, "IAM policy description", 1000);
        if (description.matches(".*\\p{Cntrl}.*")) {
            throw new IllegalArgumentException("IAM policy description contains invalid control characters.");
        }
        return description;
    }

    public String iamPolicyArn(String value) {
        String arn = required(value, "IAM policy ARN", 2048);
        int resourceStart = arn.indexOf(":policy/") + ":policy/".length();
        if (!IAM_POLICY_ARN.matcher(arn).matches()
            || resourceStart < ":policy/".length()
            || arn.length() - resourceStart > 640) {
            throw new IllegalArgumentException("Invalid IAM policy ARN.");
        }
        return arn;
    }

    public String secretIdentifier(String value) {
        String identifier = required(value, "Secret ARN or path", 2048);
        Pattern pattern = identifier.startsWith("arn:") ? SECRET_ARN : SECRET_PATH;
        if (!pattern.matcher(identifier).matches()) {
            throw new IllegalArgumentException("Invalid Secrets Manager ARN or secret path.");
        }
        return identifier;
    }

    public String secretArn(String value) {
        String arn = required(value, "Secret ARN", 2048);
        if (!SECRET_ARN.matcher(arn).matches()) {
            throw new IllegalArgumentException("AWS returned an invalid Secrets Manager ARN.");
        }
        return arn;
    }

    public List<String> secretIdentifiers(List<String> values) {
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("At least one secret ARN or name/path is required.");
        }
        if (values.size() > MAX_SECRET_INPUTS) {
            throw new IllegalArgumentException("A maximum of 100 secret inputs is allowed.");
        }

        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String value : values) {
            unique.add(secretIdentifier(value));
        }
        return new ArrayList<>(unique);
    }

    public RoleIdentifier roleIdentifier(String value) {
        String identifier = required(value, "IAM role name or ARN", 2048);
        if (!identifier.startsWith("arn:")) {
            if (!ROLE_NAME.matcher(identifier).matches()) {
                throw new IllegalArgumentException("Invalid IAM role name.");
            }
            return new RoleIdentifier(identifier, null);
        }

        Matcher matcher = ROLE_ARN.matcher(identifier);
        if (!matcher.matches() || matcher.group(3).length() > 512) {
            throw new IllegalArgumentException("Invalid IAM role ARN.");
        }
        String roleName = matcher.group(4);
        return new RoleIdentifier(roleName, identifier);
    }

    public String policyDocument(String value) {
        if (value == null || value.isBlank() || value.length() > MAX_POLICY_DOCUMENT_SIZE) {
            throw new IllegalArgumentException("IAM policy document is empty or exceeds the 6 KiB limit.");
        }
        return value;
    }

    public String auditValue(String value) {
        if (value == null) {
            return null;
        }
        String sanitized = value.replaceAll("\\p{Cntrl}", "_").trim();
        return sanitized.length() <= MAX_AUDIT_VALUE_LENGTH
            ? sanitized
            : sanitized.substring(0, MAX_AUDIT_VALUE_LENGTH);
    }

    private String required(String value, String label, int maxLength) {
        if (value == null) {
            throw new IllegalArgumentException(label + " is required.");
        }
        String sanitized = value.trim();
        if (sanitized.isEmpty() || sanitized.length() > maxLength) {
            throw new IllegalArgumentException(label + " is empty or exceeds its maximum length.");
        }
        return sanitized;
    }

    public record RoleIdentifier(String roleName, String arn) {}
}
