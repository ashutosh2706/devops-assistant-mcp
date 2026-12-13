package ai.devops.mcp.client;

import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import ai.devops.mcp.Constants.AwsTool;
import ai.devops.mcp.config.AwsConfig;
import ai.devops.mcp.governance.AwsGovernanceService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

@Component
public final class AwsClientFactory {
    
    @Value("${aws.endpoint}")
    String awsEndpoint;
    @Value("${aws.region}")
    String awsRegion;

    private final AwsConfig awsConfig;
    private final AwsGovernanceService awsGovernance;
    private final Logger logger = LoggerFactory.getLogger(AwsClientFactory.class);

    private final Map<String, SecretsManagerClient> secretsManagerClients = new ConcurrentHashMap<>();
    private final Map<String, IamClient> iamClients = new ConcurrentHashMap<>();

    public AwsClientFactory(AwsConfig awsConfig, AwsGovernanceService awsGovernance) {
        this.awsConfig = awsConfig;
        this.awsGovernance = awsGovernance;
    }

    @PostConstruct
    public void init() {
        if (awsEndpoint != null && !awsEndpoint.isBlank()) {
            logger.warn("AWS endpoint override enabled");
        }
        logger.info("AWS region: {}", awsRegion);
        logger.info("Aws clients factory initialized");
    }

    public SecretsManagerClient getSecretsManagerClient(String account, AwsTool tool) {
        awsGovernance.authorizeClientInitialization(account);
        awsGovernance.authorizeToolsCall(account, tool);
        // return the client from cache if it is already present, else create a new
        // lazy initialization
        return secretsManagerClients.computeIfAbsent(account, this::createSecretsManagerClient);
    }

    public IamClient getIamClient(String account, AwsTool tool) {
        awsGovernance.authorizeClientInitialization(account);
        awsGovernance.authorizeToolsCall(account, tool);
        return iamClients.computeIfAbsent(account, this::createIamClient);
    }


    private SecretsManagerClient createSecretsManagerClient(String account) {

        var config=awsConfig.accounts().get(account);

        AwsSessionCredentials credentials = AwsSessionCredentials.create(
            config.accessKeyId(), config.secretAccessKey(), config.sessionToken()
        );

        StaticCredentialsProvider credentialsProvider = StaticCredentialsProvider.create(credentials);

        var builder = SecretsManagerClient.builder()
            .region(Region.of(awsRegion))
            .credentialsProvider(credentialsProvider);

        if (awsEndpoint != null && !awsEndpoint.isBlank()) {
            builder.endpointOverride(URI.create(awsEndpoint));
        }

        return builder.build();
    }

    private IamClient createIamClient(String account) {
        var config = awsConfig.accounts().get(account);

        AwsSessionCredentials credentials = AwsSessionCredentials.create(
            config.accessKeyId(), config.secretAccessKey(), config.sessionToken()
        );
        StaticCredentialsProvider credentialsProvider = StaticCredentialsProvider.create(credentials);

        var builder = IamClient.builder()
            .region(Region.of(awsRegion))
            .credentialsProvider(credentialsProvider);

        if (awsEndpoint != null && !awsEndpoint.isBlank()) {
            builder.endpointOverride(URI.create(awsEndpoint));
        }

        return builder.build();
    }



    @PreDestroy
    public void close() {
        logger.info("Closing all aws clients");
        secretsManagerClients.values().forEach(SecretsManagerClient::close);
        iamClients.values().forEach(IamClient::close);
    }

}
