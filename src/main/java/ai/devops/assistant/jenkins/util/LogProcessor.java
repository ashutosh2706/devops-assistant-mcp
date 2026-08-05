package ai.devops.assistant.jenkins.util;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogProcessor {

    private static final Pattern JENKINS_META_ANNOTATION =
            Pattern.compile("\u001B\\[8m.*?\u001B\\[0m");
    private static final Pattern ANSI_ESCAPE =
            Pattern.compile("\u001B\\[[0-9;?]*[ -/]*[@-~]");
    private static final Pattern BLANK_NEWLINES =
            Pattern.compile("(?m)(?:^[ \\t]*\\R){2,}");

    private static final List<Pattern> MARKER_PATTERNS = List.of(
            Pattern.compile("^\\[Pipeline].*\\R?", Pattern.MULTILINE),
            Pattern.compile("^\\+.*\\R?", Pattern.MULTILINE)
    );

    private static final List<Pattern> NOISE_PATTERNS = List.of(
            Pattern.compile("^\\s*in field .*$", Pattern.MULTILINE),
            Pattern.compile("^\\s*in object .*$", Pattern.MULTILINE),
            Pattern.compile("^\\s*at PluginClassLoader for .*$", Pattern.MULTILINE),
            Pattern.compile("^\\s*at org\\.codehaus\\..*$", Pattern.MULTILINE),
            Pattern.compile("^\\s*at hudson\\.model\\..*$", Pattern.MULTILINE),
            Pattern.compile("^\\s*at\\s+(?:java\\.|javax\\.|jdk\\.).*(?:\\R|$)", Pattern.MULTILINE)    // jdk stack frame
    );

    public static Pipeline pipeline() {
        return new Pipeline();
    }

    public static class Pipeline {
        private String processedLog;

        public Pipeline input(String input) {
            this.processedLog = input;
            return this;
        }

        public Pipeline filterJenkinsAnnotation() {
            processedLog = JENKINS_META_ANNOTATION.matcher(processedLog).replaceAll("");
            processedLog = ANSI_ESCAPE.matcher(processedLog).replaceAll("");
            return this;
        }

        public Pipeline extractStageLog(String stageName) {
            StringBuilder result = new StringBuilder();
            boolean insideStage = false;
            String[] lines = processedLog.split("\\R");
            for(String line: lines) {
                Matcher matcher = Pattern.compile("^\\[Pipeline]\\s+\\{\\s+\\((.+)\\)$").matcher(line);
                if (matcher.matches()) {
                    String currentStage = matcher.group(1).trim();
                    if (insideStage) {
                        break;
                    }

                    if (currentStage.equalsIgnoreCase(stageName)) {
                        insideStage = true;
                        continue;
                    }
                }
                if (!insideStage) {
                    continue;
                }
                if (line.equals("[Pipeline] End of Pipeline")) {
                    break;
                }

                if (!line.isBlank()) {
                    result.append(line).append(System.lineSeparator());
                }
            }

            processedLog = result.toString().trim();
            return this;
        }

        public Pipeline removeMarkers() {
            MARKER_PATTERNS.forEach(pattern -> processedLog = pattern.matcher(processedLog).replaceAll(""));
            return this;
        }

        public Pipeline suppressNoise() {
            NOISE_PATTERNS.forEach(pattern -> processedLog = collapseMatches(processedLog, pattern));
            return this;
        }

        public Pipeline collapseBlankLines() {
            processedLog = BLANK_NEWLINES.matcher(processedLog).replaceAll("\n");
            return this;
        }

        public Pipeline collapseDuplicateLines() {
            StringBuilder result = new StringBuilder();
            String previous = null;
            int duplicateCount = 0;

            for (String line : processedLog.split("\\R", -1)) {
                String normalized = line.stripTrailing();
                if (normalized.equals(previous)) {
                    duplicateCount++;
                    continue;
                }
                if (duplicateCount > 0) {
                    result.append(String.format("... [%s ", previous))
                            .append(duplicateCount)
                            .append(" times]")
                            .append(System.lineSeparator());
                    duplicateCount = 0;
                }
                result.append(line).append(System.lineSeparator());
                previous = normalized;
            }

//            if (duplicateCount > 0) {
//                result.append(String.format("... [%s ", previous))
//                        .append(duplicateCount)
//                        .append(" times]")
//                        .append(System.lineSeparator());
//            }

            processedLog = result.toString();
            return this;
        }

        public String process() {
            return processedLog;
        }

    }

    private static String collapseMatches(String log, Pattern pattern) {
        StringBuilder result = new StringBuilder();
        int removed = 0;
        for (String line : log.split("\\R", -1)) {
            if (pattern.matcher(line).matches()) {
                removed++;
                continue;
            }

            if (removed > 0) {
                result.append("... [")
                        .append(removed)
                        .append(" Common frames removed]")
                        .append(System.lineSeparator());

                removed = 0;
            }
            result.append(line)
                    .append(System.lineSeparator());
        }

        if (removed > 0) {
            result.append("... [")
                    .append(removed)
                    .append(" Common frames removed]")
                    .append(System.lineSeparator());
        }
        return result.toString();
    }
}
