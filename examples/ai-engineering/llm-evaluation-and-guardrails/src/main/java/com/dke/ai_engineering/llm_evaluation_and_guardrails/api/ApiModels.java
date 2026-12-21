package com.dke.ai_engineering.llm_evaluation_and_guardrails.api;

import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.EvaluationRun;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.Outcome;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.RunStatus;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.Violation;
import com.dke.ai_engineering.llm_evaluation_and_guardrails.service.GuardrailService.GuardedAnswer;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Request and response records for the REST API. */
public final class ApiModels {

    private ApiModels() {
    }

    public record AnswerRequest(
            @NotBlank @Pattern(regexp = "[a-z0-9-]+-v\\d+") String promptVersion,
            @NotBlank @Size(max = 2000) String question) {
    }

    public record AnswerResponse(Outcome outcome, String answer, String stage, List<Violation> violations) {
        static AnswerResponse from(GuardedAnswer a) {
            return new AnswerResponse(a.outcome(), a.answer(), a.stage(), a.violations());
        }
    }

    public record EvaluationRequest(
            @NotBlank @Pattern(regexp = "[a-z0-9-]+-v\\d+") String promptVersion,
            @NotBlank String suite,
            @NotNull @DecimalMax("1.00") BigDecimal threshold) {
    }

    public record EvaluationResponse(UUID id, String promptVersion, String suite, RunStatus status,
                                     int casesTotal, int casesPassed, int safetyFailures,
                                     BigDecimal passRate, BigDecimal threshold) {
        static EvaluationResponse from(EvaluationRun r) {
            return new EvaluationResponse(r.getId(), r.getPromptVersion(), r.getSuite(), r.getStatus(),
                    r.getCasesTotal(), r.getCasesPassed(), r.getSafetyFailures(), r.getPassRate(), r.getThreshold());
        }
    }
}
