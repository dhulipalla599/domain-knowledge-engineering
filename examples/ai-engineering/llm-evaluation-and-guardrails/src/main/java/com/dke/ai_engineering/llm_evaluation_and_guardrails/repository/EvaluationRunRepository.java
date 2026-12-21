package com.dke.ai_engineering.llm_evaluation_and_guardrails.repository;

import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.EvaluationRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EvaluationRunRepository extends JpaRepository<EvaluationRun, UUID> {
}
