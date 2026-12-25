package com.example.demo.config;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Configuration
public class VectorStoreConfig {

    private static final Logger log = LoggerFactory.getLogger(VectorStoreConfig.class);

    private record SchemeEntry(String category, String content) {}

    @Bean
    public VectorStore vectorStore(
            EmbeddingModel embeddingModel,
            ObjectMapper objectMapper,
            @Value("classpath:schemes.json") Resource schemesResource) throws IOException {

        SimpleVectorStore store = SimpleVectorStore.builder(embeddingModel).build();
        File cacheFile = new File("schemes-vectors.json");

        if (cacheFile.exists()) {
            log.info("Loading cached scheme embeddings from {}", cacheFile.getAbsolutePath());
            store.load(cacheFile);
            return store;
        }

        log.info("Generating fresh embeddings from schemes.json via Ollama...");
        List<SchemeEntry> entries = objectMapper.readValue(
                schemesResource.getInputStream(), new TypeReference<>() {});

        List<Document> documents = entries.stream()
                .map(entry -> new Document(entry.content(), Map.of("category", entry.category().toUpperCase())))
                .toList();

        store.add(documents);
        store.save(cacheFile);
        log.info("Indexed {} government scheme documents and saved cache.", documents.size());
        return store;
    }
}

