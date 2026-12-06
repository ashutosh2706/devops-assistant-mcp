package ai.devops.mcp.exceptions;

public class SecretUpdateLockTimeoutException extends Exception {

    public SecretUpdateLockTimeoutException(String message) {
        super(message);
    }
    
}
