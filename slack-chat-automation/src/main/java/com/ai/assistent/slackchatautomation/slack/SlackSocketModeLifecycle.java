package com.ai.assistent.slackchatautomation.slack;

import com.ai.assistent.slackchatautomation.config.SlackProperties;
import com.ai.assistent.slackchatautomation.processing.ChannelMessageDecision;
import com.ai.assistent.slackchatautomation.processing.ChannelMessageProcessor;
import com.slack.api.bolt.App;
import com.slack.api.bolt.AppConfig;
import com.slack.api.bolt.jakarta_socket_mode.SocketModeApp;
import com.slack.api.methods.request.chat.ChatPostMessageRequest;
import com.slack.api.methods.response.conversations.ConversationsInfoResponse;
import com.slack.api.model.event.MessageEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class SlackSocketModeLifecycle implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(SlackSocketModeLifecycle.class);

    private final SlackProperties slackProperties;
    private final ChannelMessageProcessor channelMessageProcessor;

    private volatile boolean running;
    private SocketModeApp socketModeApp;

    public SlackSocketModeLifecycle(
            SlackProperties slackProperties, ChannelMessageProcessor channelMessageProcessor) {
        this.slackProperties = slackProperties;
        this.channelMessageProcessor = channelMessageProcessor;
    }

    @Override
    public void start() {
        if (!slackProperties.isEnabled()) {
            log.info("Slack integration disabled");
            return;
        }
        if (!slackProperties.isSocketMode()) {
            throw new IllegalStateException("Only Slack Socket Mode is wired right now");
        }
        validateRequiredProperties();

        try {
            AppConfig appConfig = AppConfig.builder()
                    .singleTeamBotToken(slackProperties.getBotToken())
                    .build();
            App app = new App(appConfig);

            app.event(MessageEvent.class, (req, ctx) -> {
                MessageEvent event = req.getEvent();
                if (event == null || event.getSubtype() != null || event.getBotId() != null || !StringUtils.hasText(event.getText())) {
                    return ctx.ack();
                }

                String channelName = resolveChannelName(ctx, event.getChannel());
                ChannelMessageDecision decision = channelMessageProcessor.process(
                        slackProperties.getWorkspaceDomain(),
                        firstNonBlank(event.getTeam(), ctx.getTeamId()),
                        slackProperties.getWorkspaceDomain(),
                        event.getChannel(),
                        channelName,
                        event.getText());

                if (decision.matched() && slackProperties.isReplyEnabled() && StringUtils.hasText(decision.summary())) {
                    String threadTs = slackProperties.isReplyInThread() && StringUtils.hasText(event.getThreadTs())
                            ? event.getThreadTs()
                            : event.getTs();
                    ctx.client().chatPostMessage(ChatPostMessageRequest.builder()
                            .channel(event.getChannel())
                            .threadTs(slackProperties.isReplyInThread() ? threadTs : null)
                            .text(decision.summary())
                            .build());
                }
                return ctx.ack();
            });

            socketModeApp = new SocketModeApp(slackProperties.getAppToken(), app);
            socketModeApp.startAsync();
            running = true;
            log.info("Slack Socket Mode listener started for workspace {}", slackProperties.getWorkspaceDomain());
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to start Slack Socket Mode listener", exception);
        }
    }

    private void validateRequiredProperties() {
        if (!StringUtils.hasText(slackProperties.getBotToken())) {
            throw new IllegalStateException("app.slack.bot-token is required when Slack is enabled");
        }
        if (!StringUtils.hasText(slackProperties.getAppToken())) {
            throw new IllegalStateException("app.slack.app-token is required when Slack Socket Mode is enabled");
        }
    }

    private String resolveChannelName(com.slack.api.bolt.context.builtin.EventContext ctx, String channelId) {
        try {
            ConversationsInfoResponse response = ctx.client().conversationsInfo(r -> r.channel(channelId));
            if (response.isOk() && response.getChannel() != null && StringUtils.hasText(response.getChannel().getName())) {
                return response.getChannel().getName();
            }
        } catch (Exception exception) {
            log.warn("Unable to resolve Slack channel name for {}: {}", channelId, exception.getMessage());
        }
        return channelId;
    }

    private String firstNonBlank(String first, String second) {
        if (StringUtils.hasText(first)) {
            return first;
        }
        return StringUtils.hasText(second) ? second : null;
    }

    @Override
    public void stop() {
        if (socketModeApp != null) {
            try {
                socketModeApp.stop();
            } catch (Exception exception) {
                log.warn("Error while stopping Slack Socket Mode listener: {}", exception.getMessage());
            }
        }
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }
}
