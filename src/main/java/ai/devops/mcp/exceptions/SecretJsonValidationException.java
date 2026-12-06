package ai.devops.mcp.exceptions;

public class SecretJsonValidationException extends RuntimeException {

    public SecretJsonValidationException(String message) {
        super(message);
    }

    public SecretJsonValidationException(String message, Throwable t) {
        super(message);
    }
    
}
