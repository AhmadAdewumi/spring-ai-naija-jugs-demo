package com.naijajugs.demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.stereotype.Service;

/**
 *-- This handles user queries using the RAG pipeline.
 *--  Uses the RetrievalAugmentationAdvisor to automatically:
 *  - fetch relevant document chunks,
 *  - augment the user’s question,
 *  - and generate the final answer.
 */
@Service
public class
RAGService {
    private final ChatClient chatClient;
    private final RetrievalAugmentationAdvisor ragAdvisor;

    public RAGService(ChatClient.Builder chatClient, RetrievalAugmentationAdvisor ragAdvisor) {
        this.ragAdvisor = ragAdvisor;
        this.chatClient = chatClient
                .defaultAdvisors(ragAdvisor)
                .build();
    }

    public String getAnswerToQuestion(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
