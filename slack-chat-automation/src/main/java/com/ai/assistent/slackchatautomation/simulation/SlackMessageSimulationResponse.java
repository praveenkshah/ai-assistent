package com.ai.assistent.slackchatautomation.simulation;

public record SlackMessageSimulationResponse(
        boolean matched,
        String service,
        String summary,
        String reason) {
}
