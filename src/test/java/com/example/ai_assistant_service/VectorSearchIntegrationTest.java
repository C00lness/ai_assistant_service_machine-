package com.example.ai_assistant_service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.ai.ollama.init.pull-model-strategy=never",
        "spring.kafka.listener.auto-startup=false"
})
@Testcontainers
class VectorSearchIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres")
    );

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public EmbeddingModel mockEmbeddingModel() {
            return new EmbeddingModel() {
                @Override
                public EmbeddingResponse call(EmbeddingRequest request) {
                    float[] vector = new float[768];
                    vector[0] = 0.5f;
                    return new EmbeddingResponse(List.of(new Embedding(vector, 0)));
                }

                @Override
                public float[] embed(Document document) {
                    float[] vector = new float[768];
                    vector[0] = 0.5f;
                    return vector;
                }
            };
        }

        @Bean
        @Primary
        public PgVectorStore testVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
            return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                    .dimensions(768)
                    .initializeSchema(true)
                    .build();
        }
    }

    @Autowired
    private PgVectorStore vectorStore;

    @Test
    void shouldStoreAndRetrieveMachineManualSection() {
        Document doc = new Document(
                "ОШИБКА E-402: ПАДЕНИЕ ДАВЛЕНИЯ В ГИДРОСИСТЕМЕ",
                Map.of("source", "test-manual")
        );
        vectorStore.add(List.of(doc));

        List<Document> results = vectorStore.similaritySearch(
                SearchRequest.builder().query("E-402").topK(1).build()
        );

        assertThat(results).isNotEmpty();
        assertThat(results.getFirst().getText()).contains("E-402");
    }

    @org.springframework.test.context.DynamicPropertySource
    static void configureProperties(org.springframework.test.context.DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}
