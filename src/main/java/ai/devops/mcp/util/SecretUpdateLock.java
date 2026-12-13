package ai.devops.mcp.util;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import ai.devops.mcp.exceptions.SecretUpdateLockTimeoutException;

@Component
@Primary
public class SecretUpdateLock implements UpdateLock {

     private static final int LOCK_COUNT = 256;
     
     private static final long LOCK_TIMEOUT_SECONDS = 30;

     private final ReentrantLock[] locks = IntStream.range(0, LOCK_COUNT)
            .mapToObj(i -> new ReentrantLock())
            .toArray(ReentrantLock[]::new);

    @Override
    public <T> T execute(String lockKey, Supplier<T> operation) 
        throws SecretUpdateLockTimeoutException, InterruptedException {

        // always returns same hashcode for a secret id, thus same index in the lock array
        // this ensures a secret id always uses the same lock for updation  
        int index = Math.floorMod(lockKey.hashCode(), LOCK_COUNT);
        ReentrantLock lock = locks[index];
        
        boolean acquired=false;
        try {
            acquired = lock.tryLock(LOCK_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!acquired) {
                throw new SecretUpdateLockTimeoutException("Timed out waiting for secret update lock");
            }

            return operation.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw e;
        } finally {
            if (acquired) {
                lock.unlock();
            }
        }
    }
    
}
