package ai.devops.mcp.util;

import java.util.function.Supplier;

import ai.devops.mcp.exceptions.SecretUpdateLockTimeoutException;

public interface SecretUpdateLock {
    <T> T execute(String lockKey, Supplier<T> operation) throws SecretUpdateLockTimeoutException, InterruptedException;
}
