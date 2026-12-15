package com.dke.telecom.service_assurance_and_outage_management.api;

import com.dke.telecom.service_assurance_and_outage_management.domain.IllegalIncidentStateException;
import com.dke.telecom.service_assurance_and_outage_management.service.AssuranceRuleViolation;
import com.dke.telecom.service_assurance_and_outage_management.service.IncidentNotFound;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AssuranceRuleViolation.class)
    ProblemDetail onRule(AssuranceRuleViolation e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        p.setTitle(e.getCode());
        return p;
    }

    @ExceptionHandler(IllegalIncidentStateException.class)
    ProblemDetail onState(IllegalIncidentStateException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        p.setTitle("ILLEGAL_STATE_TRANSITION");
        return p;
    }

    @ExceptionHandler(IncidentNotFound.class)
    ProblemDetail onNotFound(IncidentNotFound e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
