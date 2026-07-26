package com.spring.ai.devops.assistant.jenkins;

public final class FieldProperties {
    
    public static final String ACTION_CAUSE = "hudson.model.CauseAction";
    public static final String PARAMETERS_DEFINITION = "hudson.model.ParametersDefinitionProperty";

    public static final class ParametersDefinitionProperty {
        public static final String PARAMETER_STRING = "hudson.model.StringParameterDefinition";
        public static final String PARAMETER_BOOLEAN = "hudson.model.BooleanParameterDefinition";
        public static final String PARAMETER_CHOICE = "hudson.model.ChoiceParameterDefinition";
    }
}
