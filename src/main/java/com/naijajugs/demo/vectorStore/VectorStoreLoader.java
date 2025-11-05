package com.naijajugs.demo.vectorStore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * This class Loads and prepares our documents when the app starts so that the AI can retrieve relevant context from there later.
 * Without it, the vector store stays empty and our RAG pipeline can’t find or use our data.
 * Acts like a small ETL pipeline:
 *  - Extract: Read markdown files
 *  - Transform: Split text into chunks and create embeddings
 *  - Load: Store the embeddings in memory for later retrieval (via RAG)
 */
@Component
public class VectorStoreLoader implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(VectorStoreLoader.class);

    //-- In-memory vector database (configured earlier)
    private final SimpleVectorStore vectorStore;

    //-- Our source markdown file
    @Value("classpath:jug-sessions.md")
    private Resource jugSessionsFile;

    public VectorStoreLoader(SimpleVectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Loading the document into vector store");

        //-- 1. Extract: read the markdown and convert it into Document objects
        //-- we are basically turning the raw document content into clean, consistent, text-based input.
        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder().build();
        MarkdownDocumentReader markdownReader = new MarkdownDocumentReader(this.jugSessionsFile, config);
        List<Document> documents = markdownReader.get();

        //-- 2. Transform: split large text into token-sized chunks for embedding
        //-- We cannot embed the doc in a go as embedding models have token limits, so we have to split it into small chunks
        TokenTextSplitter textSplitter = new TokenTextSplitter();
        List<Document> splitDocuments = textSplitter.apply(documents);

        // 3. Load: embed and store the chunks in our vector store
        //-- Each chunk -> converted to vector(using the embedding model) -> stored in vector store
        this.vectorStore.add(splitDocuments);
        log.info("Vector Store loaded with {} document chunks.", splitDocuments.size());
    }
}
