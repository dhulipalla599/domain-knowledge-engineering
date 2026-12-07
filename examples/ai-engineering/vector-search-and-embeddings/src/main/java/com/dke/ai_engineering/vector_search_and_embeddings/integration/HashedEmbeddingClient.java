package com.dke.ai_engineering.vector_search_and_embeddings.integration;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Deterministic stub: a hashed bag-of-words vector with a tiny synonym table so that
 * "couch" and "sofa" land on the same dimension. No network, no API key, same input gives the same vector.
 */
@Component
public class HashedEmbeddingClient implements EmbeddingClient {

    static final int DIMENSIONS = 256;

    private static final Set<String> STOPWORDS = Set.of(
            "a", "an", "and", "the", "for", "of", "to", "in", "on", "with", "my", "me", "i", "is", "it", "that", "this", "or", "at", "by");

    private static final Map<String, String> SYNONYMS = Map.of(
            "couch", "sofa", "settee", "sofa", "loveseat", "sofa",
            "small", "compact", "tiny", "compact",
            "hoover", "vacuum", "drape", "curtain",
            "cushion", "pillow", "dark", "blackout");

    @Override
    public String modelId() {
        return "hashed-bow-v1";
    }

    @Override
    public int dimensions() {
        return DIMENSIONS;
    }

    @Override
    public double[] embed(String text) {
        double[] v = new double[DIMENSIONS];
        for (String raw : text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (raw.length() < 2 || STOPWORDS.contains(raw)) continue;
            String token = raw.length() > 3 && raw.endsWith("s") ? raw.substring(0, raw.length() - 1) : raw;
            token = SYNONYMS.getOrDefault(token, token);
            v[Math.floorMod(token.hashCode(), DIMENSIONS)] += 1;
        }
        double norm = Math.sqrt(java.util.Arrays.stream(v).map(x -> x * x).sum());
        if (norm > 0) {
            for (int i = 0; i < v.length; i++) v[i] /= norm;
        }
        return v;
    }
}
