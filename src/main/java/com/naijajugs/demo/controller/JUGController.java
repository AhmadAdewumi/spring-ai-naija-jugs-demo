package com.naijajugs.demo.controller;

import com.naijajugs.demo.service.RAGService;
import com.naijajugs.demo.pojos.SuggestedTitles;
import com.naijajugs.demo.service.AiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JUGController {
    private final AiService aiService;
    private final RAGService ragService;

    public JUGController(AiService aiService, RAGService ragService) {
        this.aiService = aiService;
        this.ragService = ragService;
    }

    @GetMapping("/joke")
    public String getJoke() {
        return aiService.getJoke();
    }

    @GetMapping("/suggest-title")
    public String suggestTitle(@RequestParam String topic){
        return aiService.getSuggestedTitles(topic);
    }

    @GetMapping("/suggest-titles-structured")
    public SuggestedTitles suggestTitlesStructured(@RequestParam String topic) {
        return aiService.getSuggestedTitlesStructured(topic);
    }

    @GetMapping("/suggest-titles-structured/better")
    public SuggestedTitles suggestTitlesStructuredBetterWay(@RequestParam String topic) {
        return aiService.getSuggestedTitlesStructuredBetterWay(topic);
    }

    @GetMapping("/ask")
    public String askQuestion(@RequestParam String question) {
        return ragService.getAnswerToQuestion(question);
    }


}
