package com.example.ai_assistant_service.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ManualIngestionRunner implements ApplicationRunner {

    private final VectorStore vectorStore;

    @Value("classpath:docs/machine-manual.txt")
    private Resource manualResource;

    @Override
    public void run(ApplicationArguments args) {
        // Проверяем, есть ли уже документы в pgvector, чтобы не дублировать при рестарте
        List<Document> existing = vectorStore.similaritySearch(
                SearchRequest.builder().query("ОШИБКА E-101").topK(1).build()
        );

        if (!existing.isEmpty()) {
            log.info("Документация станка уже проиндексирована в pgvector. Пропускаем загрузку.");
            return;
        }

        log.info("Начинаем индексацию документации станка в pgvector...");
        TextReader textReader = new TextReader(manualResource);
        textReader.getCustomMetadata().put("source", "machine-manual.txt");

        // Режем текст на чанки по ~300 токенов с небольшим перекрытием
        TokenTextSplitter splitter = new TokenTextSplitter(300, 100, 5, 1000, true);
        String fullText = textReader.get().getFirst().getText();
        assert fullText != null;
        String[] sections = fullText.split("(?=\\n\\d+\\.\\s+ОШИБКА)");

        List<Document> chunks = java.util.Arrays.stream(sections)
                .map(String::trim)
                .filter(s -> s.contains("ОШИБКА"))
                .map(section -> new Document(section, java.util.Map.of("source", "machine-manual.txt")))
                .toList();

        vectorStore.add(chunks);
        log.info("Индексация завершена! Загружено фрагментов: {}", chunks.size());
    }
}
