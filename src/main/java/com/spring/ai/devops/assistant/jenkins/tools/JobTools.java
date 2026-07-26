package com.spring.ai.devops.assistant.jenkins.tools;

import org.springframework.stereotype.Component;

import com.spring.ai.devops.assistant.jenkins.JenkinsService;

@Component
public class JobTools {
    
    private final JenkinsService jenkinsService;

    public JobTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }


    public void listJobs() {}

    public void jobInfo() {}

    public void jobConfig() {}

    public void disableJob() {}

    public void enableJob() {}

}
