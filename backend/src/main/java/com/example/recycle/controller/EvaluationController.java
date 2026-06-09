package com.example.recycle.controller;

import com.example.recycle.model.EvaluationRequest;
import com.example.recycle.model.EvaluationResult;
import com.example.recycle.service.EvaluationService;
import com.example.recycle.service.PhoneService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {
    private final PhoneService phoneService;
    private final EvaluationService evaluationService;

    public EvaluationController(PhoneService phoneService, EvaluationService evaluationService) {
        this.phoneService = phoneService;
        this.evaluationService = evaluationService;
    }

    @PostMapping
    public EvaluationResult evaluate(@Valid @RequestBody EvaluationRequest request) {
        var phone = phoneService.getById(request.phoneId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "手机型号不存在"));
        return evaluationService.evaluate(phone, request);
    }
}
