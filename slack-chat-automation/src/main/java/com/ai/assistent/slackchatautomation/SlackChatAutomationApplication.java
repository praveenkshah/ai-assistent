package com.ai.assistent.slackchatautomation;

import com.ai.assistent.slackchatautomation.config.OpenAiProperties;
import com.ai.assistent.slackchatautomation.config.SlackProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({SlackProperties.class, OpenAiProperties.class})
public class SlackChatAutomationApplication {

    public static void main(String[] args) {
        SpringApplication.run(SlackChatAutomationApplication.class, args);
    }
}
