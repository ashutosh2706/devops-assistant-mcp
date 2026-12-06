package ai.devops.mcp.governance;

import ai.devops.mcp.Constants.AwsTool;

public interface ToolGovernance {
    void validateAccount(String account);
    void authorizeToolsCall(String account, AwsTool tool);
    void authorizeClientInitialization(String account);
}
