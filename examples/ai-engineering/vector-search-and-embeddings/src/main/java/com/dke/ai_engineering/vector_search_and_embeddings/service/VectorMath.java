package com.dke.ai_engineering.vector_search_and_embeddings.service;

/** Cosine similarity. Vectors of different length are a bug, not a low score. */
public final class VectorMath {

    private VectorMath() {}

    public static double norm(double[] v) {
        double sum = 0;
        for (double x : v) sum += x * x;
        return Math.sqrt(sum);
    }

    public static double cosine(double[] a, double[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("Vector length mismatch: " + a.length + " vs " + b.length);
        }
        double dot = 0;
        for (int i = 0; i < a.length; i++) dot += a[i] * b[i];
        double denom = norm(a) * norm(b);
        return denom == 0 ? 0 : dot / denom;
    }
}
