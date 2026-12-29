package com.example.ai_assistant_service.tools;

import com.example.ai_assistant_service.dto.ProgramDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Slf4j
@Component
public class MachineDiagnosticTools {

    private final RestClient restClient;
    private final boolean mockMode;

    public MachineDiagnosticTools(
            @Value("${integration.program-service.url}") String programServiceUrl,
            @Value("${integration.program-service.mock-mode}") boolean mockMode) {
        this.restClient = RestClient.builder().baseUrl(programServiceUrl).build();
        this.mockMode = mockMode;
    }

    @Tool(description = "Получить параметры программы гибки из program-service по её ID (metalType, thickness в мм, length в мм, status)")
    public ProgramDto getProgramById(
            @ToolParam(description = "Числовой ID программы гибки") Long programId) {

        log.info(">>> [AI AGENT TOOL] Вызов getProgramById(id={}), mockMode={}", programId, mockMode);

        if (mockMode) {
            if (programId == 12L) {
                return new ProgramDto(12L, "Короб-нерж-XL", "Корпус щита", "Stainless Steel", 5.5, 2200.0, 10, "ACTIVE", "ermek");
            }
            return new ProgramDto(programId, "Профиль-П", "Стандартный гиб", "Steel", 2.0, 1000.0, 50, "DRAFT", "ermek");
        }

        return restClient.get()
                .uri("/api/programs/{id}", programId)
                .retrieve()
                .body(ProgramDto.class);
    }

    @Tool(description = "Получить список текущих активных программ гибки со статусом ACTIVE, если оператор не указал конкретный ID программы")
    public List<ProgramDto> getActivePrograms() {

        log.info(">>> [AI AGENT TOOL] Вызов getActivePrograms(), mockMode={}", mockMode);

        if (mockMode) {
            return List.of(
                    new ProgramDto(12L, "Короб-нерж-XL", "Корпус щита", "Stainless Steel", 5.5, 2200.0, 10, "ACTIVE", "ermek")
            );
        }

        return restClient.get()
                .uri("/api/programs/status/{status}", "ACTIVE")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
