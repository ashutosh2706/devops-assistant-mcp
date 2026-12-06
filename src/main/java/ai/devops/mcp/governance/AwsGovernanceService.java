package ai.devops.mcp.governance;

import org.springframework.stereotype.Service;

import ai.devops.mcp.Constants.AwsTool;
import ai.devops.mcp.config.AwsConfig;
import ai.devops.mcp.exceptions.AwsGovernanceException;
import ai.devops.mcp.exceptions.UnauthorizedToolException;

@Service
public class AwsGovernanceService implements ToolGovernance {

    private final AwsConfig awsConfig;

    public AwsGovernanceService(AwsConfig awsConfig) {
        this.awsConfig = awsConfig;
    }


    @Override
    public void validateAccount(String account) {
        if (account == null || account.isBlank() || !awsConfig.profile().accounts().containsKey(account)) {
            throw new AwsGovernanceException("AWS account is not configured for use or inaccessible");
        }
    }

    @Override
    public void authorizeToolsCall(String account, AwsTool tool) {
        validateAccount(account);
        var policy = awsConfig.governance().accounts().get(account);
        if (policy == null || policy.allowedTools() == null || !policy.allowedTools().contains(tool)) {
            throw new UnauthorizedToolException(String.format("MCP tool [%s] is not authrorized for this action", tool.name()));
        }
    }

    @Override
    public void authorizeClientInitialization(String account) {
        validateAccount(account);
        var policy = awsConfig.governance().accounts().get(account);
        if (policy == null || !policy.enabled()) {
            throw new AwsGovernanceException(String.format("AWS account [%s] is not authrorized for this action", account));
        }
        
    }
    
}
