package com.ai.assistent.slackchatautomation.openai;

import com.ai.assistent.slackchatautomation.channelrule.ChannelRule;
import com.ai.assistent.slackchatautomation.config.OpenAiProperties;
import com.ai.assistent.slackchatautomation.processing.ChannelMessageDecision;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
public class OpenAiRuleEvaluator {

    private static final Logger log = LoggerFactory.getLogger(OpenAiRuleEvaluator.class);

    private final OpenAiProperties openAiProperties;
    private final ObjectMapper objectMapper;

    public OpenAiRuleEvaluator(OpenAiProperties openAiProperties, ObjectMapper objectMapper) {
        this.openAiProperties = openAiProperties;
        this.objectMapper = objectMapper;
    }

    public boolean isEnabled() {
        return openAiProperties.isEnabled() && StringUtils.hasText(openAiProperties.getApiKey());
    }

    public ChannelMessageDecision evaluate(ChannelRule channelRule, String message) {
        try {
            RestClient restClient = RestClient.builder()
                    .baseUrl(openAiProperties.getBaseUrl())
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + openAiProperties.getApiKey())
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build();

            Map<String, Object> requestBody = new LinkedHashMap<>();
            requestBody.put("model", openAiProperties.getModel());
            requestBody.put("instructions",
                    "Evaluate the Slack message against the channel rule. "
                            + "Return only valid JSON with keys matched (boolean), service (string or null), "
                            + "summary (string or null), reason (string).");
            requestBody.put("input", List.of(
                    Map.of("role", "developer", "content", channelRule.getInstruction()),
                    Map.of(
                            "role",
                            "user",
                            "content",
                            "Workspace: " + channelRule.getWorkspace()
                                    + "\nChannel: " + channelRule.getChannelName()
                                    + "\nChannel Identifier: " + channelRule.getChannelId()
                                    + "\nSlack message:\n" + message
                                    + "\n\nReturn JSON only.")));
            requestBody.put("max_output_tokens", 300);

            JsonNode response = restClient.post()
                    .uri("/responses")
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);

            String outputText = extractOutputText(response);
            JsonNode decision = objectMapper.readTree(outputText);
            return new ChannelMessageDecision(
                    decision.path("matched").asBoolean(false),
                    readNullableText(decision, "service"),
                    readNullableText(decision, "summary"),
                    decision.path("reason").asText("Evaluated by OpenAI"),
                    true);
        } catch (Exception exception) {
            log.warn("OpenAI evaluation failed, falling back to local analyzer: {}", exception.getMessage());
            return null;
        }
    }

    private String extractOutputText(JsonNode response) {
        String outputText = response.path("output_text").asText(null);
        if (StringUtils.hasText(outputText)) {
            return outputText;
        }

        JsonNode outputArray = response.path("output");
        if (outputArray.isArray()) {
            for (JsonNode item : outputArray) {
                JsonNode content = item.path("content");
                if (content.isArray()) {
                    for (JsonNode block : content) {
                        String text = block.path("text").asText(null);
                        if (StringUtils.hasText(text)) {
                            return text;
                        }
                    }
                }
            }
        }
        throw new IllegalStateException("OpenAI response did not contain output text");
    }

    private String readNullableText(JsonNode node, String fieldName) {
        JsonNode field = node.path(fieldName);
        if (field.isMissingNode() || field.isNull()) {
            return null;
        }
        String value = field.asText();
        return StringUtils.hasText(value) ? value : null;
    }
}
