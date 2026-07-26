package com.spring.ai.devops.assistant.jenkins.tools;

import org.springframework.stereotype.Component;

import com.spring.ai.devops.assistant.jenkins.JenkinsService;

@Component
public class ConsoleLogTools {
    
    private final JenkinsService jenkinsService;

    public ConsoleLogTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    public void consoleOutput(String job) {}

    public void failedStage(String job) {}

    public void consoleTail(String job) {}

    public void searchConsole(String job, String text) {}

}
