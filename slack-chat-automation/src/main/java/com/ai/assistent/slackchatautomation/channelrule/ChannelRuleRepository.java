package com.ai.assistent.slackchatautomation.channelrule;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChannelRuleRepository extends JpaRepository<ChannelRule, Long> {

    boolean existsByWorkspaceAndChannelId(String workspace, String channelId);

    Optional<ChannelRule> findByWorkspaceAndChannelId(String workspace, String channelId);

    Optional<ChannelRule> findByWorkspaceIdAndChannelId(String workspaceId, String channelId);

    Optional<ChannelRule> findByWorkspaceDomainAndChannelId(String workspaceDomain, String channelId);

    Optional<ChannelRule> findByWorkspaceAndChannelName(String workspace, String channelName);

    Optional<ChannelRule> findByWorkspaceIdAndChannelName(String workspaceId, String channelName);

    Optional<ChannelRule> findByWorkspaceDomainAndChannelName(String workspaceDomain, String channelName);

    Optional<ChannelRule> findFirstByChannelId(String channelId);
}
