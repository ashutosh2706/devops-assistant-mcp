package ai.devops.mcp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class ToolAuditService {
    
    private final Logger logger = LoggerFactory.getLogger(ToolAuditService.class);

    @PostConstruct
    public void init() {
        logger.info("Tool audit service configured for use");
    }

    public <E extends Enum<E>> void record(String toolName, String account, E outcome, long execTime) {
        logger.info("Audit log: [Tool {}, Account {}, Result {}, ExecutionTime {}ms]", 
            toolName, 
            account, 
            outcome.name(), 
            execTime
        );
    }
}
