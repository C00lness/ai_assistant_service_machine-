package com.example.ai_assistant_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private static final String TOPIC = "program-events";

    public void sendDiagnosticEvent(Long programId, String summary, String username) {
        try {
            Map<String, Object> payload = Map.of(
                    "event", "AI_DIAGNOSTIC_RUN",
                    "programId", programId != null ? programId : 0L,
                    "programName", summary,
                    "createdBy", username != null ? username : "operator"
            );
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(TOPIC, String.valueOf(programId), json);
            log.info("Событие аудита ИИ отправлено в Kafka ({}): {}", TOPIC, json);
        } catch (Exception e) {
            log.error("Ошибка отправки события ИИ в Kafka: {}", e.getMessage());
        }
    }
}
