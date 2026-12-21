package com.dke.ai_engineering.llm_evaluation_and_guardrails.integration;

/** Port to the language model. Production: Amazon Bedrock or another provider behind the LLM gateway. */
public interface LlmClient {

    String complete(String promptVersion, String question);
}
