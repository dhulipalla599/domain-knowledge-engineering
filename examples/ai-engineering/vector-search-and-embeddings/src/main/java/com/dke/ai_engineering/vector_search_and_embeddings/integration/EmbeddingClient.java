package com.dke.ai_engineering.vector_search_and_embeddings.integration;

/** Port to the embedding model. Production: Amazon Bedrock, OpenAI or a self-hosted model behind this interface. */
public interface EmbeddingClient {

    /** Model id including version, e.g. "hashed-bow-v1". Stored next to every vector. */
    String modelId();

    /** Vector length the index expects for {@link #modelId()}. */
    int dimensions();

    double[] embed(String text);
}
