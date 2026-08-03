package ai.devops.assistant.jenkins;

public final class FieldProperties {
    
    public static final String ACTION_CAUSE = "hudson.model.CauseAction";
    public static final String PARAMETERS_DEFINITION = "hudson.model.ParametersDefinitionProperty";

    public static final class ParametersDefinitionProperty {
        public static final String PARAMETER_STRING = "hudson.model.StringParameterDefinition";
        public static final String PARAMETER_BOOLEAN = "hudson.model.BooleanParameterDefinition";
        public static final String PARAMETER_CHOICE = "hudson.model.ChoiceParameterDefinition";
    }

    public static final String MONITOR_DATA = "monitorData";

    public static final class MonitorDataProperties {
        public static final String SWAP = "hudson.node_monitors.SwapSpaceMonitor";
        public static final String DISK = "hudson.node_monitors.DiskSpaceMonitor";
        public static final String ARCH = "hudson.node_monitors.ArchitectureMonitor";
        public static final String CLOCK = "hudson.node_monitors.ClockMonitor";
    }

    public static final String WF_CLASS = "org.jenkinsci.plugins.workflow.job.WorkflowJob";
}
