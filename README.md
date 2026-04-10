# ai-assistent

`ai-assistent` is a parent project for configurable automation agents.

Current module:

- `slack-chat-automation`: stores Slack channel automation rules in a local H2 database.

## Design

This project starts with an empty database by default.
No channel mappings or instructions are seeded automatically.

That means each new user must add their own:

- Slack workspace
- Slack workspace ID
- Slack workspace domain
- Slack channel ID
- Channel name
- Instruction text
- Active/inactive status

## Run

```bash
mvn -pl slack-chat-automation spring-boot:run
```

To pass credentials/config from outside, export environment variables or provide Spring properties at runtime.
Nothing is hardcoded in the service.

Example:

```bash
export SLACK_ENABLED=true
export SLACK_SOCKET_MODE=true
export SLACK_WORKSPACE_DOMAIN=curefit.slack.com
export SLACK_BOT_TOKEN=xoxb-...
export SLACK_APP_TOKEN=xapp-...
export SLACK_SIGNING_SECRET=...
export OPENAI_ENABLED=true
export OPENAI_API_KEY=sk-...
export OPENAI_MODEL=gpt-4.1-mini

mvn -pl slack-chat-automation spring-boot:run
```

## Slack Chat Automation

After startup:

- App: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/slack-chat-automation`
- Username: `sa`
- Password: ``

Useful endpoints:

- `GET /api/channel-rules`
- `POST /api/channel-rules`
- `PUT /api/channel-rules/{id}`
- `DELETE /api/channel-rules/{id}`

Example payload:

```json
{
  "workspaceId": "T0ARR2LG49K",
  "workspaceDomain": "local-setup.slack.com",
  "workspace": "curefit.slack.com",
  "channelId": "C0123456789",
  "channelName": "billing-support",
  "instruction": "Reply only to billing or refund related questions. Ignore everything else.",
  "active": true
}
```

This module currently provides configuration storage only. Slack event handling and model-based reply execution can be added on top of these stored rules later.

Now included:

- externalized Slack credentials
- externalized OpenAI credentials
- Socket Mode Slack listener
- local simulation endpoint

For real Slack usage, store either the real Slack `channelId` or a recognizable `channelName`.
Using the real Slack channel ID is preferred.
