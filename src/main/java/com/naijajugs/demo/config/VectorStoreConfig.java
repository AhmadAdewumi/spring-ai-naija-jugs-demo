package com.naijajugs.demo.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * This config gives us the ability to convert text to embeddings, store those embeddings in memory, and later retrieve similar ones when needed.
 * -- For our RAG setup, we need 2 key things for it to work
 *  - Something that creates embeddings --> i.e. turns texts into numbers
 *  - And somewhere to store those embeddings (Vector store)
 * -- OpenAiApi is our connection to OpenAI or any compatible API
 * -- OpenAiEmbeddingModel wraps that API and exposes a clean method for generating embeddings from text.
 */
@Configuration
public class VectorStoreConfig {

    //-- This bean is required by Spring for it to know how to create embeddings, i.e. turn our files into embeddings
    @Bean
    public EmbeddingModel embeddingModel(OpenAiApi openAiApi) {
        return new OpenAiEmbeddingModel(openAiApi);
    }

    //-- This bean defines the in-memory database that will store all our text chunks (as vectors)
    @Bean
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore
                .builder(embeddingModel) //-- we wire the bean
                .build();
    }
}
