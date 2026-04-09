package com.ai.assistent.slackchatautomation.channelrule;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChannelRuleRequest(
        @NotBlank
        @Size(max = 128)
        String workspace,
        @NotBlank
        @Size(max = 64)
        String channelId,
        @NotBlank
        @Size(max = 128)
        String channelName,
        @NotBlank
        @Size(max = 4000)
        String instruction,
        boolean active) {
}
