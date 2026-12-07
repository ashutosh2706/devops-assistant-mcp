package ai.devops.mcp.exceptions;

public class SecretAlreadyExistsException extends RuntimeException {

    public SecretAlreadyExistsException(String message) {
        super(message);
    }
    
}
