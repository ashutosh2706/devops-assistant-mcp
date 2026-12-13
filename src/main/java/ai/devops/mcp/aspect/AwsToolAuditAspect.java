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
import ai.devops.mcp.util.InputSanitizer;

@Component
@Aspect
public class AwsToolAuditAspect {

    private final ToolAuditService awsToolAuditService;
    private final InputSanitizer inputSanitizer;
    private final Logger logger = LoggerFactory.getLogger(AwsToolAuditAspect.class);

    public AwsToolAuditAspect(ToolAuditService awsToolAuditService, InputSanitizer inputSanitizer) {
        this.awsToolAuditService = awsToolAuditService;
        this.inputSanitizer = inputSanitizer;
    }

    @Around(value = "@annotation(ai.devops.mcp.annotations.AwsToolAudit)")
    public Object audit(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AwsToolAudit toolAudit = signature.getMethod().getAnnotation(AwsToolAudit.class);

        String account = inputSanitizer.auditValue(extractAccount(joinPoint));
        String resourceContext = extractAuditContext(toolAudit.toolName(), joinPoint.getArgs());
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
                resourceContext,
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

    String extractAuditContext(String toolName, Object[] args) {
        return switch (toolName) {
            case "AWS_CREATE_SECRET",
                 "AWS_FETCH_SECRET_KEY_VALUE",
                 "AWS_GET_SECRET_METADATA",
                 "AWS_UPDATE_SECRET" ->
                "SecretPath: " + auditString(argument(args, 1));
            case "AWS_CREATE_IAM_POLICY" ->
                "PolicyName: " + auditString(argument(args, 1));
            case "AWS_UPDATE_IAM_POLICY" ->
                "PolicyName: " + policyName(argument(args, 1))
                    + ", SecretPaths: " + auditList(argument(args, 2));
            case "AWS_ATTACH_IAM_ROLE_PERMISSION_POLICY" ->
                "PolicyName: " + policyName(argument(args, 2))
                    + ", RoleName: " + roleName(argument(args, 1));
            case "AWS_FETCH_IAM_ROLE_PERMISSION_POLICY" ->
                "RoleName: " + roleName(argument(args, 1));
            default -> "Resource: unavailable";
        };
    }

    private Object argument(Object[] args, int index) {
        return args != null && args.length > index ? args[index] : null;
    }

    private String auditString(Object value) {
        return value instanceof String string
            ? inputSanitizer.auditValue(string)
            : "<missing>";
    }

    private String auditList(Object value) {
        if (!(value instanceof Iterable<?> values)) {
            return "<missing>";
        }
        java.util.List<String> sanitized = new java.util.ArrayList<>();
        values.forEach(item -> sanitized.add(auditString(item)));
        return sanitized.toString();
    }

    private String policyName(Object value) {
        if (!(value instanceof String policyArn)) {
            return "<missing>";
        }
        int separator = policyArn.lastIndexOf('/');
        String name = separator >= 0 ? policyArn.substring(separator + 1) : policyArn;
        return inputSanitizer.auditValue(name);
    }

    private String roleName(Object value) {
        if (!(value instanceof String roleIdentifier)) {
            return "<missing>";
        }
        int separator = roleIdentifier.lastIndexOf('/');
        String name = separator >= 0 ? roleIdentifier.substring(separator + 1) : roleIdentifier;
        return inputSanitizer.auditValue(name);
    }
}
