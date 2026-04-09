package com.ai.assistent.slackchatautomation.processing;

import com.ai.assistent.slackchatautomation.channelrule.ChannelRule;
import com.ai.assistent.slackchatautomation.channelrule.ChannelRuleRepository;
import com.ai.assistent.slackchatautomation.openai.OpenAiRuleEvaluator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ChannelMessageProcessor {

    private final ChannelRuleRepository channelRuleRepository;
    private final OpenAiRuleEvaluator openAiRuleEvaluator;
    private final RuleBasedMessageAnalyzer ruleBasedMessageAnalyzer;

    public ChannelMessageProcessor(
            ChannelRuleRepository channelRuleRepository,
            OpenAiRuleEvaluator openAiRuleEvaluator,
            RuleBasedMessageAnalyzer ruleBasedMessageAnalyzer) {
        this.channelRuleRepository = channelRuleRepository;
        this.openAiRuleEvaluator = openAiRuleEvaluator;
        this.ruleBasedMessageAnalyzer = ruleBasedMessageAnalyzer;
    }

    @Transactional(readOnly = true)
    public ChannelMessageDecision process(String workspace, String channelId, String channelName, String message) {
        ChannelRule channelRule = findRule(workspace, channelId, channelName);

        if (!channelRule.isActive()) {
            return new ChannelMessageDecision(false, null, null, "Channel rule is inactive", false);
        }

        if (openAiRuleEvaluator.isEnabled()) {
            ChannelMessageDecision openAiDecision = openAiRuleEvaluator.evaluate(channelRule, message);
            if (openAiDecision != null) {
                return openAiDecision;
            }
        }

        return ruleBasedMessageAnalyzer.analyze(channelRule, message);
    }

    private ChannelRule findRule(String workspace, String channelId, String channelName) {
        return channelRuleRepository.findByWorkspaceAndChannelId(workspace.trim(), channelId.trim())
                .or(() -> {
                    if (StringUtils.hasText(channelName)) {
                        return channelRuleRepository.findByWorkspaceAndChannelName(workspace.trim(), normalizeChannelName(channelName));
                    }
                    return java.util.Optional.empty();
                })
                .or(() -> {
                    if (StringUtils.hasText(channelName)) {
                        return channelRuleRepository.findByWorkspaceAndChannelName(
                                workspace.trim(), "#" + normalizeChannelName(channelName));
                    }
                    return java.util.Optional.empty();
                })
                .orElseThrow(() -> new IllegalArgumentException(
                        "Channel rule not found for workspace/channelId: " + workspace + "/" + channelId));
    }

    private String normalizeChannelName(String channelName) {
        return channelName.startsWith("#") ? channelName : channelName.replaceFirst("^#+", "");
    }
}
