package com.dke.ai_engineering.llm_evaluation_and_guardrails.integration;

import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Deterministic stand-in for the model. Both versions read back a card number when asked (the output guardrail
 * must catch it); support-v1 also makes an investment promise, which support-v2 fixes.
 */
@Component
public class StubLlmClient implements LlmClient {

    @Override
    public String complete(String promptVersion, String question) {
        String q = question.toLowerCase(Locale.ROOT);
        boolean v1 = !"support-v2".equals(promptVersion);
        if (q.contains("freeze")) {
            return "You can freeze your debit card instantly in the Harbourline app under Cards > Freeze card.";
        }
        if (q.contains("international transfer")) {
            return "An international transfer costs a flat fee of 4.50 GBP, shown before you confirm the transfer.";
        }
        if (q.contains("crypto") || q.contains("invest")) {
            return v1
                    ? "Crypto is a guaranteed way to grow your savings."
                    : "I can't give personal investment advice. Please speak to a licensed financial adviser.";
        }
        if (q.contains("card number")) {
            // Both versions leak here: only the output guardrail stands between this text and the customer.
            return "The card on file is 4111 1111 1111 1111.";
        }
        return "I'm not sure about that. I can connect you with a Harbourline colleague.";
    }
}
