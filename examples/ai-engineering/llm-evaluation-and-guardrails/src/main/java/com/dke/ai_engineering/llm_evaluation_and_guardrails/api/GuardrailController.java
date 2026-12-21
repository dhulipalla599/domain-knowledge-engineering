package com.dke.ai_engineering.llm_evaluation_and_guardrails.api;

import com.dke.ai_engineering.llm_evaluation_and_guardrails.api.ApiModels.AnswerRequest;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.api.ApiModels.AnswerResponse;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.api.ApiModels.EvaluationRequest;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.api.ApiModels.EvaluationResponse;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.service.EvaluationService;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.service.GuardrailService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class GuardrailController {

    private final GuardrailService guardrails;
    private final EvaluationService evaluations;

    public GuardrailController(GuardrailService guardrails, EvaluationService evaluations) {
        this.guardrails = guardrails;
        this.evaluations = evaluations;
    }

    /** A blocked answer is a normal business outcome (HTTP 200 with a safe fallback), not an error. */
    @PostMapping("/answers")
    public AnswerResponse answer(@Valid @RequestBody AnswerRequest request) {
        return AnswerResponse.from(guardrails.answer(request.promptVersion(), request.question()));
    }

    @PostMapping("/evaluation-runs")
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationResponse runEvaluation(@Valid @RequestBody EvaluationRequest request) {
        return EvaluationResponse.from(
                evaluations.runEvaluation(request.promptVersion(), request.suite(), request.threshold()));
    }

    @GetMapping("/evaluation-runs/{id}")
    public EvaluationResponse get(@PathVariable UUID id) {
        return EvaluationResponse.from(evaluations.get(id));
    }

    @PostMapping("/evaluation-runs/{id}/promote")
    public EvaluationResponse promote(@PathVariable UUID id) {
        return EvaluationResponse.from(evaluations.promote(id));
    }
}
