package com.dke.ai_engineering.vector_search_and_embeddings.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.stream.Collectors;

/** Stores a vector as comma-separated text so H2 can hold it. In production this column is pgvector's vector(n). */
@Converter
public class VectorConverter implements AttributeConverter<double[], String> {

    @Override
    public String convertToDatabaseColumn(double[] vector) {
        return vector == null ? null : Arrays.stream(vector).mapToObj(Double::toString).collect(Collectors.joining(","));
    }

    @Override
    public double[] convertToEntityAttribute(String text) {
        return text == null || text.isBlank() ? null : Arrays.stream(text.split(",")).mapToDouble(Double::parseDouble).toArray();
    }
}
