package com.spring.ai.devops.assistant;

import org.hibernate.validator.internal.util.logging.Log_.logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;

import com.spring.ai.devops.assistant.jenkins.config.JenkinsConfig;
import com.spring.ai.devops.assistant.jenkins.tools.BuildTools;

@SpringBootApplication
@EnableConfigurationProperties(JenkinsConfig.class)
public class Application implements CommandLineRunner {

	private static final org.slf4j.Logger logger = LoggerFactory.getLogger(Application.class);
	@Value("${spring.application.name}")
	private String application;
	@Value("${server.port}")
	private String port;

	public static void main(String[] args) {
		ApplicationContext context = SpringApplication.run(Application.class, args);
		System.out.println(context.getBean(BuildTools.class));
	}

	@Override
	public void run(String... args) throws Exception {
		logger.info("{} started on port: {}", application, port);
	}
}
