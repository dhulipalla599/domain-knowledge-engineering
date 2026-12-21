package com.dke.ai_engineering.llm_evaluation_and_guardrails.repository;

import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.EvalCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvalCaseRepository extends JpaRepository<EvalCase, Long> {

    List<EvalCase> findBySuiteOrderById(String suite);
}
