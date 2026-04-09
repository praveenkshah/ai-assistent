package com.ai.assistent.slackchatautomation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.slack")
public class SlackProperties {

    private boolean enabled;
    private boolean socketMode = true;
    private String workspaceDomain;
    private String botToken;
    private String signingSecret;
    private String appToken;
    private boolean replyEnabled = true;
    private boolean replyInThread = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isSocketMode() {
        return socketMode;
    }

    public void setSocketMode(boolean socketMode) {
        this.socketMode = socketMode;
    }

    public String getWorkspaceDomain() {
        return workspaceDomain;
    }

    public void setWorkspaceDomain(String workspaceDomain) {
        this.workspaceDomain = workspaceDomain;
    }

    public String getBotToken() {
        return botToken;
    }

    public void setBotToken(String botToken) {
        this.botToken = botToken;
    }

    public String getSigningSecret() {
        return signingSecret;
    }

    public void setSigningSecret(String signingSecret) {
        this.signingSecret = signingSecret;
    }

    public String getAppToken() {
        return appToken;
    }

    public void setAppToken(String appToken) {
        this.appToken = appToken;
    }

    public boolean isReplyEnabled() {
        return replyEnabled;
    }

    public void setReplyEnabled(boolean replyEnabled) {
        this.replyEnabled = replyEnabled;
    }

    public boolean isReplyInThread() {
        return replyInThread;
    }

    public void setReplyInThread(boolean replyInThread) {
        this.replyInThread = replyInThread;
    }
}
