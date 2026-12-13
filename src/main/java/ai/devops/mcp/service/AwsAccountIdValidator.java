package ai.devops.mcp.service;

import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import ai.devops.mcp.config.AwsConfig;

@Service
public class AwsAccountIdValidator {

    private static final Pattern ACCOUNT_ID = Pattern.compile("^[0-9]{12}$");

    private final AwsConfig awsConfig;

    public AwsAccountIdValidator(AwsConfig awsConfig) {
        this.awsConfig = awsConfig;
    }

    public String requireAccountId(String account) {
        AwsConfig.AccountConfig accountConfig = awsConfig.accounts() == null
            ? null
            : awsConfig.accounts().get(account);
        if (accountConfig == null
            || accountConfig.id() == null
            || !ACCOUNT_ID.matcher(accountConfig.id()).matches()) {
            throw new IllegalStateException(
                "A valid 12-digit AWS account ID must be configured for the selected account."
            );
        }
        return accountConfig.id();
    }

    public String validateArn(String account, String arn) {
        String[] arnParts = arn == null ? new String[0] : arn.split(":", 6);
        if (arnParts.length != 6
            || !"arn".equals(arnParts[0])
            || arnParts[1].isBlank()
            || arnParts[2].isBlank()
            || arnParts[4].isBlank()
            || arnParts[5].isBlank()) {
            throw new IllegalArgumentException("Invalid AWS ARN.");
        }
        if (!requireAccountId(account).equals(arnParts[4])) {
            throw new IllegalArgumentException(
                "AWS ARN account ID does not match the selected configured account."
            );
        }
        return arn;
    }
}
