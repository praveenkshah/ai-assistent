package com.ai.assistent.slackchatautomation.channelrule;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/channel-rules")
public class ChannelRuleController {

    private final ChannelRuleService channelRuleService;

    public ChannelRuleController(ChannelRuleService channelRuleService) {
        this.channelRuleService = channelRuleService;
    }

    @GetMapping
    public List<ChannelRuleResponse> findAll() {
        return channelRuleService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChannelRuleResponse create(@Valid @RequestBody ChannelRuleRequest request) {
        return channelRuleService.create(request);
    }

    @PutMapping("/{id}")
    public ChannelRuleResponse update(@PathVariable("id") Long id, @Valid @RequestBody ChannelRuleRequest request) {
        return channelRuleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        channelRuleService.delete(id);
    }
}
