package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CitizenDtos {

    private CitizenDtos() {}

    public enum SchemeCategory {
        ALL, KISAN, KIDS, DAUGHTER, ELDERS, BUSINESS
    }

    public enum SupportedLanguage {
        ENGLISH, HINDI, MARATHI
    }

    public record CitizenQueryRequest(
            String sessionId,
            SchemeCategory category,
            SupportedLanguage language,
            @Min(0) @Max(120) Integer age,
            @NotBlank(message = "Question cannot be empty")
            @Size(max = 1000, message = "Question must be under 1000 characters")
            String question
    ) {}
}
