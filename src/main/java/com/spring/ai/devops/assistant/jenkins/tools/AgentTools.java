package com.spring.ai.devops.assistant.jenkins.tools;

import org.springframework.stereotype.Component;

import com.spring.ai.devops.assistant.jenkins.JenkinsService;

@Component
public class AgentTools {
    

    private final JenkinsService jenkinsService;

    public AgentTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    public void listAgents() {}

    public void agentInfo(String agent) {}

    public void offlineAgents() {}

    public void onlineAgents() {}
}
