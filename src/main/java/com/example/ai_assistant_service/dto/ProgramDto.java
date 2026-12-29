package com.example.ai_assistant_service.dto;

public record ProgramDto(
        Long id,
        String name,
        String description,
        String metalType,
        Double thickness,
        Double length,
        Integer quantity,
        String status,
        String createdBy
) {}

