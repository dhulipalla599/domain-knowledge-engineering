package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service;

import org.springframework.http.HttpStatus;

/** A broken business rule, with the HTTP status the API should answer with. */
public class WarehouseException extends RuntimeException {

    private final HttpStatus status;

    public WarehouseException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
