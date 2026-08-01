package ai.devops.assistant.jenkins;

import ai.devops.assistant.jenkins.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

@Component
public class JenkinsService {
    
    private final JenkinsClient jenkinsClient;
    private final Logger logger = LoggerFactory.getLogger(JenkinsService.class);

    public JenkinsService(JenkinsClient jenkinsClient) {
        this.jenkinsClient = jenkinsClient;
    }

    public BuildInfo getBuildInfo(String job, String buildNumber) {
        JsonNode json = jenkinsClient.getBuildInfo(
            job,
            buildNumber,
            "number,duration,result,timestamp,url,inProgress,previousBuild[number],nextBuild[number]"
        );

        logger.debug("Response: {}", json.toPrettyString());
        var nextBuild = json.path("nextBuild").get("number");
        var prevBuild = json.path("previousBuild").get("number");
        return new BuildInfo(
                job,
                json.path("url").asText(),
                json.path("number").asInt(),
                json.path("result").asText(),
                json.path("timestamp").asLong(),
                json.path("duration").asLong(),
                json.path("inProgress").asBoolean(),
                nextBuild == null ? null : nextBuild.asInt(),
                prevBuild == null ? null : prevBuild.asInt()
        );
    }


    public String triggerBuild(String job) {
        jenkinsClient.buildJob(job, null);
        return String.format("Build triggered for job [%s]", job);
    }

    public String abortBuild(String job) {
        jenkinsClient.abortJob(job);
        return String.format("Job [%s] build aborted.", job);
    }

    private BuildInfo emptyBuildInfo(JobInfo jobInfo) {
        return new BuildInfo(
                jobInfo.name(),
                jobInfo.url(),
                null,
                "NOT FOUND",
                null,
                null,
                null,
                null,
                null
        );
    }


    public BuildInfo getBuildState(String job, BuildState buildState) {
        JobInfo jobInfo = getJobInfo(job);
        int buildStateNumber = buildState.getBuildStateNumber(jobInfo);
        return buildStateNumber == 0 ? emptyBuildInfo(jobInfo) : getBuildInfo(job, String.valueOf(buildStateNumber));
    }


    public JobInfo getJobInfo(String job) {
        JsonNode json = jenkinsClient.getJobInfo(
            job, 
            "name,description,url,firstBuild[number],lastBuild[number],healthReport,lastCompletedBuild[number],lastFailedBuild[number],lastStableBuild[number],lastSuccessfulBuild[number],lastUnstableBuild[number],lastUnsuccessfulBuild[number],nextBuildNumber,disabled,inQueue"
        );

        return new JobInfo(
            json.path("name").asText(), 
            json.path("description").asText(), 
            json.path("url").asText(), 
            json.path("firstBuild").path("number").asInt(), 
            json.path("lastBuild").path("number").asInt(),
            new HealthReport(json.path("healthReport").path("score").asInt(), json.path("healthReport").path("description").asText()), 
            json.path("lastCompletedBuild").path("number").asInt(), 
            json.path("lastFailedBuild").path("number").asInt(), 
            json.path("lastStableBuild").path("number").asInt(), 
            json.path("lastSuccessfulBuild").path("number").asInt(), 
            json.path("lastUnstableBuild").path("number").asInt(), 
            json.path("lastUnsuccessfulBuild").path("number").asInt(), 
            json.path("nextBuildNumber").asInt(), 
            json.path("disabled").asBoolean(), 
            json.path("inQueue").asBoolean());
    }

    public String getJobConfig(String job) {
        return jenkinsClient.getJobConfigXML(job);
    }

    public List<BuildParam> getJobBuildParameters(String job) {
        JsonNode node = jenkinsClient.getJobBuildParameters(job);
        List<BuildParam> buildParams = new ArrayList<>();
        if (node == null) return buildParams;
        node.forEach(def -> {
            BuildParam param = new BuildParam(
                    def.path("type").asText(),
                    def.path("name").asText(),
                    def.path("defaultParameterValue").path("value").asText(),
                    def.path("description").asText()
            );
            buildParams.add(param);
        });
        return buildParams;
    }

    public List<BuildInfo> getJobBuildHistory(String job, Integer historyCount) {
        JsonNode history = jenkinsClient.getJobBuildHistory(job, historyCount == null ? 15 : historyCount);
        List<BuildInfo> builds = new ArrayList<>();
        history.path("builds").forEach(build -> {
            BuildInfo info = new BuildInfo(
                    job,
                    build.path("url").asText(),
                    build.path("number").asInt(),
                    build.path("result").asText(),
                    build.path("timestamp").asLong(),
                    build.path("duration").asLong(),
                    build.path("inProgress").asBoolean(),
                    build.path("nextBuild") == null ? null : build.path("nextBuild").path("number").asInt(),
                    build.path("previousBuild") == null ? null : build.path("previousBuild").path("number").asInt()
            );
            builds.add(info);
        });
        return builds;
    }

    public String disableJob(String job) {
        jenkinsClient.disableJob(job);
        return String.format("Job [%s] disabled.", job);
    }

    public String enableJob(String job) {
        jenkinsClient.enableJob(job);
        return String.format("Job [%s] enabled.", job);
    }

    public List<QueueItem> listAllQueuedItems() {
        JsonNode node = jenkinsClient.listAllQueued();
        List<QueueItem> queueItems = new ArrayList<>();
        node.forEach(item -> {
            QueueItem queueItem = new QueueItem(
                    item.path("id").asInt(),
                    item.path("blocked").asBoolean(),
                    item.path("task").path("url").asText(),
                    item.path("task").path("name").asText(),
                    item.path("why").asText(),
                    item.path("stuck").asBoolean(),
                    item.path("inQueueSince").asLong()
            );
            queueItems.add(queueItem);
        });
        return queueItems;
    }

    public String cancelQueuedItem(String queueId) {
        JsonNode node = jenkinsClient.getQueuedItem(queueId);
        if (node.get("executable") != null) {
            return String.format("Job with queueId [%s] has already started building.", queueId);
        }
        jenkinsClient.cancelQueuedItem(queueId);
        return String.format("Job in queue with queueId [%s] was cancelled.", queueId);
    }

    public List<Computer.Info> listAllAgents() {
        List<Computer.Info> computers = new ArrayList<>();
        JsonNode allAgents = jenkinsClient.listAllAgents();
        for (var computer: allAgents.path("computer")) {
            List<String> labels = new ArrayList<>();
            for (var label: computer.path("assignedLabels")) {
                labels.add(label.path("name").asText());
            }

            computers.add(new Computer.Info(
                    computer.path("displayName").asText(),
                    labels,
                    computer.path("description").asText(),
                    computer.path("offline").asBoolean(),
                    computer.path("idle").asBoolean(),
                    computer.path("numExecutors").asInt(),
                    computer.path("offlineCauseReason").asText()
            ));
        }
        return computers;
    }

    public Computer.MonitorData getAgentInfo(String agent) {
        agent = agent.strip().equalsIgnoreCase("master") || agent.strip().equalsIgnoreCase("built-in") ?
                String.format("(%s)", agent) :
                agent;

        JsonNode agentInfo = jenkinsClient.agentInfo(agent);
        List<String> labels = new ArrayList<>();
        agentInfo.path("assignedLabels").forEach((label -> {
            labels.add(label.path("name").asText());
        }));
        Computer.Info info = new Computer.Info(
                agentInfo.path("displayName").asText(),
                labels,
                agentInfo.path("description").asText(),
                agentInfo.path("offline").asBoolean(),
                agentInfo.path("idle").asBoolean(),
                agentInfo.path("numExecutors").asInt(),
                agentInfo.path("offlineCauseReason").asText()
        );

        List<Computer.Executor> executorList = new ArrayList<>();
        agentInfo.path("executors").forEach(node -> {
            JsonNode executable = node.path("currentExecutable");
            Computer.Executor executor = new Computer.Executor(
                    executable.path("fullDisplayName").asText(),
                    executable.path("url").asText()
            );
            executorList.add(executor);
        });

        JsonNode swapData = agentInfo.path(FieldProperties.MONITOR_DATA).path(FieldProperties.MonitorDataProperties.SWAP);
        JsonNode diskData = agentInfo.path(FieldProperties.MONITOR_DATA).path(FieldProperties.MonitorDataProperties.DISK);
        double avlMem = bytesToGiB(swapData.path("availablePhysicalMemory").asLong());
        double totalMem = bytesToGiB(swapData.path("availablePhysicalMemory").asLong());
        double avlDisk = bytesToGiB(diskData.path("size").asLong());
        double totalDisk = bytesToGiB(diskData.path("totalSize").asLong());
        String arch = agentInfo.path(FieldProperties.MONITOR_DATA).path(FieldProperties.MonitorDataProperties.ARCH).asText();

        return new Computer.MonitorData(
                info,
                executorList,
                String.format("%s GiB", String.valueOf(avlMem)),
                String.format("%s GiB", String.valueOf(totalMem)),
                String.format("%s GiB", String.valueOf(avlDisk)),
                String.format("%s GiB", String.valueOf(totalDisk)),
                arch
        );
    }

    private double bytesToGiB(long bytes) {
        return bytes / (1024.0 * 1024 * 1024);
    }
}
