package ai.devops.mcp;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import ai.devops.mcp.config.AwsConfig;
import ai.devops.mcp.config.JenkinsConfig;
import org.springframework.core.io.ClassPathResource;

@SpringBootApplication
@EnableConfigurationProperties(value = {
	JenkinsConfig.class, 
	AwsConfig.class
})
public class DevOpsMcpApplication implements CommandLineRunner {

	private static final org.slf4j.Logger logger = LoggerFactory.getLogger(DevOpsMcpApplication.class);
	@Value("${spring.ai.mcp.server.name}")
	private String application;
	@Value("${server.port:8080}")
	private String port;

	public static void main(String[] args) {
		SpringApplication.run(DevOpsMcpApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		var configPath = new ClassPathResource("uat-eks-v128.conf").getPath();
		logger.info("Loading kubeconfig from: {}", configPath);
		logger.info("{} started on port: {}", application, port);
	}
}
