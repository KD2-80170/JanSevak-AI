package com.example.demo.dto;

public record CitizenQueryResponse(
        String sessionId,
        String language,
        String category,
        String answer
) {}
