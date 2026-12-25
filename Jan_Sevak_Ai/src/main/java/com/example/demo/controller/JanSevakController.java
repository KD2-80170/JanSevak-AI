package com.example.demo.controller;
import javax.validation.Valid;
import com.example.demo.dto.CitizenDtos.CitizenQueryRequest;
import com.example.demo.dto.CitizenQueryResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.service.JanSevakAiService;

@RestController
@RequestMapping("/api/v1/jansevak")
public class JanSevakController {

    private final JanSevakAiService aiService;

    public JanSevakController(JanSevakAiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    public ResponseEntity<CitizenQueryResponse> askScheme(@Valid @RequestBody CitizenQueryRequest request) {
        return ResponseEntity.ok(aiService.processQuery(request));
    }
}
