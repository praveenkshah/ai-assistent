package com.ai.assistent.slackchatautomation.channelrule;

import java.time.Instant;

public record ChannelRuleResponse(
        Long id,
        String workspace,
        String workspaceId,
        String workspaceDomain,
        String channelId,
        String channelName,
        String instruction,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {

    public static ChannelRuleResponse from(ChannelRule channelRule) {
        return new ChannelRuleResponse(
                channelRule.getId(),
                channelRule.getWorkspace(),
                channelRule.getWorkspaceId(),
                channelRule.getWorkspaceDomain(),
                channelRule.getChannelId(),
                channelRule.getChannelName(),
                channelRule.getInstruction(),
                channelRule.isActive(),
                channelRule.getCreatedAt(),
                channelRule.getUpdatedAt());
    }
}
