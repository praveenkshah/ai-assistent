package com.ai.assistent.slackchatautomation.channelrule;

public record ChannelRuleResponse(
        Long id,
        String workspace,
        String channelId,
        String channelName,
        String instruction,
        boolean active) {

    public static ChannelRuleResponse from(ChannelRule channelRule) {
        return new ChannelRuleResponse(
                channelRule.getId(),
                channelRule.getWorkspace(),
                channelRule.getChannelId(),
                channelRule.getChannelName(),
                channelRule.getInstruction(),
                channelRule.isActive());
    }
}
