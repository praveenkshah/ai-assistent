package com.ai.assistent.slackchatautomation.processing;

public record ChannelMessageDecision(
        boolean matched,
        String service,
        String summary,
        String reason,
        boolean usedOpenAi) {
}
