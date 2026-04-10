package com.ai.assistent.slackchatautomation.processing;

import com.ai.assistent.slackchatautomation.channelrule.ChannelRule;
import com.ai.assistent.slackchatautomation.channelrule.ChannelRuleRepository;
import com.ai.assistent.slackchatautomation.openai.OpenAiRuleEvaluator;
import java.util.Optional;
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
    public ChannelMessageDecision process(
            String workspace,
            String workspaceId,
            String workspaceDomain,
            String channelId,
            String channelName,
            String message) {
        ChannelRule channelRule = findRule(workspace, workspaceId, workspaceDomain, channelId, channelName);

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

    private ChannelRule findRule(
            String workspace, String workspaceId, String workspaceDomain, String channelId, String channelName) {
        String normalizedChannelId = channelId.trim();
        String normalizedChannelName = StringUtils.hasText(channelName) ? normalizeChannelName(channelName) : null;

        Optional<ChannelRule> match = Optional.empty();

        if (StringUtils.hasText(workspaceId)) {
            match = channelRuleRepository.findByWorkspaceIdAndChannelId(workspaceId.trim(), normalizedChannelId)
                    .or(() -> findByChannelNameForWorkspaceId(workspaceId.trim(), normalizedChannelName));
        }
        if (match.isEmpty() && StringUtils.hasText(workspaceDomain)) {
            match = channelRuleRepository.findByWorkspaceDomainAndChannelId(workspaceDomain.trim(), normalizedChannelId)
                    .or(() -> findByChannelNameForWorkspaceDomain(workspaceDomain.trim(), normalizedChannelName));
        }
        if (match.isEmpty() && StringUtils.hasText(workspace)) {
            match = channelRuleRepository.findByWorkspaceAndChannelId(workspace.trim(), normalizedChannelId)
                    .or(() -> findByChannelNameForWorkspace(workspace.trim(), normalizedChannelName));
        }
        if (match.isEmpty()) {
            match = channelRuleRepository.findFirstByChannelId(normalizedChannelId);
        }

        return match.orElseThrow(() -> new IllegalArgumentException(
                "Channel rule not found for channelId: " + channelId));
    }

    private Optional<ChannelRule> findByChannelNameForWorkspace(String workspace, String channelName) {
        if (!StringUtils.hasText(channelName)) {
            return Optional.empty();
        }
        return channelRuleRepository.findByWorkspaceAndChannelName(workspace, channelName)
                .or(() -> channelRuleRepository.findByWorkspaceAndChannelName(workspace, "#" + channelName));
    }

    private Optional<ChannelRule> findByChannelNameForWorkspaceId(String workspaceId, String channelName) {
        if (!StringUtils.hasText(channelName)) {
            return Optional.empty();
        }
        return channelRuleRepository.findByWorkspaceIdAndChannelName(workspaceId, channelName)
                .or(() -> channelRuleRepository.findByWorkspaceIdAndChannelName(workspaceId, "#" + channelName));
    }

    private Optional<ChannelRule> findByChannelNameForWorkspaceDomain(String workspaceDomain, String channelName) {
        if (!StringUtils.hasText(channelName)) {
            return Optional.empty();
        }
        return channelRuleRepository.findByWorkspaceDomainAndChannelName(workspaceDomain, channelName)
                .or(() -> channelRuleRepository.findByWorkspaceDomainAndChannelName(workspaceDomain, "#" + channelName));
    }

    private String normalizeChannelName(String channelName) {
        return channelName.startsWith("#") ? channelName : channelName.replaceFirst("^#+", "");
    }
}
