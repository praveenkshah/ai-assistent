package com.ai.assistent.slackchatautomation.channelrule;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ChannelRuleService {

    private final ChannelRuleRepository channelRuleRepository;

    public ChannelRuleService(ChannelRuleRepository channelRuleRepository) {
        this.channelRuleRepository = channelRuleRepository;
    }

    @Transactional(readOnly = true)
    public List<ChannelRuleResponse> findAll() {
        return channelRuleRepository.findAll()
                .stream()
                .map(ChannelRuleResponse::from)
                .toList();
    }

    @Transactional
    public ChannelRuleResponse create(ChannelRuleRequest request) {
        if (channelRuleRepository.existsByWorkspaceAndChannelId(request.workspace(), request.channelId())) {
            throw new IllegalArgumentException(
                    "Channel rule already exists for workspace/channelId: "
                            + request.workspace() + "/" + request.channelId());
        }

        ChannelRule channelRule = new ChannelRule();
        apply(channelRule, request);
        return ChannelRuleResponse.from(channelRuleRepository.save(channelRule));
    }

    @Transactional
    public ChannelRuleResponse update(Long id, ChannelRuleRequest request) {
        ChannelRule channelRule = channelRuleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Channel rule not found for id: " + id));

        channelRuleRepository.findByWorkspaceAndChannelId(request.workspace(), request.channelId())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "Another channel rule already exists for workspace/channelId: "
                                    + request.workspace() + "/" + request.channelId());
                });

        apply(channelRule, request);
        return ChannelRuleResponse.from(channelRuleRepository.save(channelRule));
    }

    @Transactional
    public void delete(Long id) {
        if (!channelRuleRepository.existsById(id)) {
            throw new IllegalArgumentException("Channel rule not found for id: " + id);
        }
        channelRuleRepository.deleteById(id);
    }

    private void apply(ChannelRule channelRule, ChannelRuleRequest request) {
        channelRule.setWorkspace(request.workspace().trim());
        channelRule.setWorkspaceId(normalizeNullable(request.workspaceId()));
        channelRule.setWorkspaceDomain(normalizeNullable(request.workspaceDomain()));
        channelRule.setChannelId(request.channelId().trim());
        channelRule.setChannelName(request.channelName().trim());
        channelRule.setInstruction(request.instruction().trim());
        channelRule.setActive(request.active());
    }

    private String normalizeNullable(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
