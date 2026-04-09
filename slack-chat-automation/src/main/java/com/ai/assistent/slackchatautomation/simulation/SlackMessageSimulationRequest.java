package com.ai.assistent.slackchatautomation.simulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SlackMessageSimulationRequest(
        @NotBlank
        @Size(max = 128)
        String workspace,
        @NotBlank
        @Size(max = 64)
        String channelId,
        @NotBlank
        @Size(max = 20000)
        String message) {
}
