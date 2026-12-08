package ai.devops.mcp.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.devops.mcp.Constants.AwsAuditResult;
import ai.devops.mcp.annotations.AwsToolAudit;
import ai.devops.mcp.exceptions.AwsGovernanceException;
import ai.devops.mcp.service.ToolAuditService;

@Component
@Aspect
public class AwsToolAuditAspect {
    
    private final ToolAuditService awsToolAuditService;
    private final Logger logger = LoggerFactory.getLogger(AwsToolAuditAspect.class);

    public AwsToolAuditAspect(ToolAuditService awsToolAuditService) {
        this.awsToolAuditService = awsToolAuditService;
    }

    @Around(value = "@annotation(ai.devops.mcp.annotations.AwsToolAudit)")
    public Object audit(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AwsToolAudit toolAudit = signature.getMethod().getAnnotation(AwsToolAudit.class);

        String account = extractAccount(joinPoint);
        long start = System.currentTimeMillis();
        AwsAuditResult outcome = AwsAuditResult.SUCCESS;
        Throwable exception = null;

        try {
            return joinPoint.proceed();

        } catch (AwsGovernanceException ex) {

            outcome = AwsAuditResult.GOVERNANCE_DENIED;
            exception = ex;
            throw ex;

        } catch (Throwable ex) {
            outcome = AwsAuditResult.FAILURE;
            logger.error("{}: ", ex.getClass().getSimpleName(), ex.getMessage(), ex);
            exception = ex;
            throw ex;

        } finally {
            awsToolAuditService.record(
                toolAudit.toolName(),
                account,
                outcome,
                System.currentTimeMillis() - start,
                exception
            );
        }

    }

     private String extractAccount(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();

        if (args.length > 0) {
            return (String) args[0];
        }
        throw new RuntimeException("Invalid account parameter for tool");
    }
}
