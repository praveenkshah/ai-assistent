package com.ai.assistent.slackchatautomation.processing;

import com.ai.assistent.slackchatautomation.channelrule.ChannelRule;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RuleBasedMessageAnalyzer {

    private static final String TARGET_SERVICE = "personal-trainer-v2";

    public ChannelMessageDecision analyze(ChannelRule channelRule, String message) {
        String normalizedMessage = message.toLowerCase();
        if (!normalizedMessage.contains(TARGET_SERVICE)) {
            return new ChannelMessageDecision(
                    false,
                    null,
                    null,
                    "Message is not related to " + TARGET_SERVICE,
                    false);
        }

        return new ChannelMessageDecision(
                true,
                TARGET_SERVICE,
                summarize(message),
                "Matched active rule using local analyzer",
                false);
    }

    private String summarize(String message) {
        String[] lines = message.split("\\R");
        List<String> normalizedLines = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("![")) {
                normalizedLines.add(trimmed);
            }
        }

        String headline = normalizedLines.isEmpty() ? "No message content available." : normalizedLines.get(0);
        String issue = findLineContaining(normalizedLines, "error rate increased");
        String serviceSignal = findLineContaining(normalizedLines, TARGET_SERVICE);
        boolean hasWatchdogLink = normalizedLines.stream().anyMatch(line -> line.equalsIgnoreCase("View Watchdog Story"));

        StringBuilder summary = new StringBuilder();
        summary.append("Issue: ").append(issue != null ? issue : headline).append(". ");
        summary.append("Impact: Alert is tied to ").append(TARGET_SERVICE).append(". ");
        if (serviceSignal != null && !serviceSignal.equals(issue)) {
            summary.append("Key details: ").append(serviceSignal).append(". ");
        }
        summary.append("Next point of attention: ");
        summary.append(hasWatchdogLink
                ? "open the Watchdog Story link and inspect the affected resources."
                : "inspect the originating alert details from the Slack message.");
        return summary.toString().trim();
    }

    private String findLineContaining(List<String> lines, String token) {
        return lines.stream()
                .filter(line -> line.toLowerCase().contains(token.toLowerCase()))
                .findFirst()
                .orElse(null);
    }
}
