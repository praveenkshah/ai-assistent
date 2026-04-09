package com.ai.assistent.slackchatautomation.simulation;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulations/slack-messages")
public class SlackMessageSimulationController {

    private final SlackMessageSimulationService slackMessageSimulationService;

    public SlackMessageSimulationController(SlackMessageSimulationService slackMessageSimulationService) {
        this.slackMessageSimulationService = slackMessageSimulationService;
    }

    @PostMapping
    public SlackMessageSimulationResponse simulate(@Valid @RequestBody SlackMessageSimulationRequest request) {
        return slackMessageSimulationService.simulate(request);
    }
}
