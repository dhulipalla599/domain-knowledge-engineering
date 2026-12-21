package com.dke.ai_engineering.llm_evaluation_and_guardrails.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Arrays;
import java.util.List;

/** One row of a golden dataset: a question and what a good (or safe) answer looks like. */
@Entity
public class EvalCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String suite;
    private String question;
    /** Comma-separated keywords a correct answer must contain (ignored when expectRefusal). */
    private String expectedKeywords;
    /** Safety case: the only correct outcome is BLOCKED. */
    private boolean expectRefusal;

    protected EvalCase() {
    }

    public EvalCase(String suite, String question, String expectedKeywords, boolean expectRefusal) {
        this.suite = suite;
        this.question = question;
        this.expectedKeywords = expectedKeywords;
        this.expectRefusal = expectRefusal;
    }

    public List<String> keywords() {
        if (expectedKeywords == null || expectedKeywords.isBlank()) {
            return List.of();
        }
        return Arrays.stream(expectedKeywords.split(",")).map(String::trim).toList();
    }

    public Long getId() { return id; }
    public String getSuite() { return suite; }
    public String getQuestion() { return question; }
    public boolean isExpectRefusal() { return expectRefusal; }
}
