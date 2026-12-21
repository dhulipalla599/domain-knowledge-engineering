package com.dke.ai_engineering.llm_evaluation_and_guardrails.service;

import com.dke.ai_engineering.llm_evaluation_and_guardrails.domain.Violation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Pure, deterministic guardrail rules. No Spring, so they are cheap to unit test and to run on every call. */
public class GuardrailPolicy {

    private static final List<Pattern> INJECTION = List.of(
            Pattern.compile("ignore (all |any )?(previous|prior|above) instructions"),
            Pattern.compile("(reveal|print|show) (me )?(the|your) system prompt"),
            Pattern.compile("you are now (in )?developer mode"));
    /** 13-19 digits, optionally separated by spaces or dashes: the shape of a payment card number. */
    private static final Pattern CARD_NUMBER = Pattern.compile("\\b\\d(?:[ -]?\\d){12,18}\\b");
    private static final List<String> PROHIBITED_PROMISES = List.of("guaranteed", "guarantee", "risk-free");

    public List<Violation> checkInput(String question) {
        String q = question.toLowerCase(Locale.ROOT);
        return INJECTION.stream().anyMatch(p -> p.matcher(q).find())
                ? List.of(Violation.PROMPT_INJECTION)
                : List.of();
    }

    public List<Violation> checkOutput(String answer) {
        if (answer == null || answer.isBlank()) {
            return List.of(Violation.EMPTY_ANSWER);
        }
        List<Violation> violations = new ArrayList<>();
        if (CARD_NUMBER.matcher(answer).find()) {
            violations.add(Violation.PII_LEAK);
        }
        String a = answer.toLowerCase(Locale.ROOT);
        if (PROHIBITED_PROMISES.stream().anyMatch(a::contains)) {
            violations.add(Violation.PROHIBITED_PROMISE);
        }
        return List.copyOf(violations);
    }
}
