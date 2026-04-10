package com.ai.assistent.slackchatautomation.simulation;

import com.ai.assistent.slackchatautomation.processing.ChannelMessageDecision;
import com.ai.assistent.slackchatautomation.processing.ChannelMessageProcessor;
import org.springframework.stereotype.Service;

@Service
public class SlackMessageSimulationService {

    private final ChannelMessageProcessor channelMessageProcessor;

    public SlackMessageSimulationService(ChannelMessageProcessor channelMessageProcessor) {
        this.channelMessageProcessor = channelMessageProcessor;
    }

    public SlackMessageSimulationResponse simulate(SlackMessageSimulationRequest request) {
        ChannelMessageDecision decision = channelMessageProcessor.process(
                request.workspace().trim(),
                null,
                null,
                request.channelId().trim(),
                request.channelId().trim(),
                request.message());
        return new SlackMessageSimulationResponse(
                decision.matched(),
                decision.service(),
                decision.summary(),
                decision.reason());
    }
}
