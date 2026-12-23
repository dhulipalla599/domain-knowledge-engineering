package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service.WarehouseException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Business-rule failures and Spring's own request errors both come back as ProblemDetail. */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(WarehouseException.class)
    ProblemDetail onRuleViolation(WarehouseException e) {
        return ProblemDetail.forStatusAndDetail(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail onConcurrentLoad(DataIntegrityViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Another load changed the same data; nothing was saved");
    }
}
