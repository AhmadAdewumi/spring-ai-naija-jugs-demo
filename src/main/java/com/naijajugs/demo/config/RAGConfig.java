package com.naijajugs.demo.config;

import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *-- This class wires up the retrieval and augmentation parts of the RAG pipeline.
 * - The retriever finds relevant text chunks (from the vector store) that match a user query.
 * - The advisor injects those chunks into the model prompt before generation.
 */
@Configuration
public class RAGConfig {
    /**
     *-- This sets up the retriever.
     *-- Converts a user query into an embedding, compares it against stored vectors,
     *-- and returns the closest (most semantically similar) chunks.
     */
    @Bean
    public VectorStoreDocumentRetriever vectorStoreDocumentRetriever(VectorStore vectorStore) {
        return VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
//                .topK(2) //-- optional: limit number of results
//                .similarityThreshold(0.75) //-- optional: only include closely related chunks
                .build();
    }

    /**
     *-- This sets up the augmentation layer.
     *-- before sending a prompt to the model, it fetches context using the retriever
     *--  and appends that context to the prompt so the model can answer with real data.
     */
    @Bean
    public RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(VectorStoreDocumentRetriever retriever) {
        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(retriever)
                .build();
    }
}
