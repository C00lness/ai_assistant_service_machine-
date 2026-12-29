package com.example.ai_assistant_service.dto;

import java.util.List;

public record DiagnosisResponse(
        String errorCode,
        String component,
        String severity,
        String rootCause,
        List<String> actionSteps
) {}

