package com.ai.assistent.slackchatautomation;

import static org.assertj.core.api.Assertions.assertThat;

import com.ai.assistent.slackchatautomation.channelrule.ChannelRuleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SlackChatAutomationApplicationTests {

    @Autowired
    private ChannelRuleRepository channelRuleRepository;

    @Test
    void contextLoadsWithEmptyDatabase() {
        assertThat(channelRuleRepository.count()).isZero();
    }
}
