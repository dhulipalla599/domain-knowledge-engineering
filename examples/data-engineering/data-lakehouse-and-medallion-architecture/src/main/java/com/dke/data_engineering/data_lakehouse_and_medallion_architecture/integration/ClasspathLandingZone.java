package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.integration;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.service.LakehouseException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Deterministic stand-in for S3: reads CSV files from src/main/resources/sample-data/. */
@Component
public class ClasspathLandingZone implements LandingZone {

    @Override
    public List<String> readLines(String sourceFile) {
        ClassPathResource file = new ClassPathResource("sample-data/" + sourceFile);
        if (!file.exists()) {
            throw new LakehouseException(HttpStatus.NOT_FOUND, "Source file " + sourceFile + " not found in landing zone");
        }
        try (InputStream in = file.getInputStream()) {
            List<String> lines = Arrays.asList(new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R"));
            return lines.stream().skip(1).filter(l -> !l.isBlank()).toList();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + sourceFile, e);
        }
    }
}
