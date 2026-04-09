package com.ai.assistent.slackchatautomation.channelrule;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChannelRuleRepository extends JpaRepository<ChannelRule, Long> {

    boolean existsByChannelId(String channelId);

    Optional<ChannelRule> findByChannelId(String channelId);
}
