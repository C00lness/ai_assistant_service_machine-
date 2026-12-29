package com.example.ai_assistant_service.dto;

public record DiagnosisRequest(
        String errorCode,
        String symptoms,
        Long programId
) {}

