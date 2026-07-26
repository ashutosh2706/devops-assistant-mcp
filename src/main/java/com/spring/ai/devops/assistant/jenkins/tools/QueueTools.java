package com.spring.ai.devops.assistant.jenkins.tools;

import org.springframework.stereotype.Component;

import com.spring.ai.devops.assistant.jenkins.JenkinsService;

@Component
public class QueueTools {
    
    private final JenkinsService jenkinsService;

    public QueueTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    public void listQueue() {}

    public void cancelQueueItem() {}

    

}
