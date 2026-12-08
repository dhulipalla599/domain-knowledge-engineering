package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.service;

import org.springframework.http.HttpStatus;

/** A business-rule violation that carries the HTTP status the API should return. */
public class LakehouseException extends RuntimeException {

    private final HttpStatus status;

    public LakehouseException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
