package com.dke.logistics.last_mile_delivery.api;

import com.dke.logistics.last_mile_delivery.domain.DeliveryRuleException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(DeliveryRuleException.NotFound.class)
    ProblemDetail notFound(DeliveryRuleException e) {
        return problem(HttpStatus.NOT_FOUND, "Delivery not found", e);
    }

    @ExceptionHandler(DeliveryRuleException.InvalidTransition.class)
    ProblemDetail conflict(DeliveryRuleException e) {
        return problem(HttpStatus.CONFLICT, "Invalid delivery state", e);
    }

    @ExceptionHandler(DeliveryRuleException.WrongDriver.class)
    ProblemDetail forbidden(DeliveryRuleException e) {
        return problem(HttpStatus.FORBIDDEN, "Driver not assigned", e);
    }

    @ExceptionHandler(DeliveryRuleException.ProofRejected.class)
    ProblemDetail unprocessable(DeliveryRuleException e) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "Proof of delivery rejected", e);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail concurrent(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The delivery was updated concurrently, reload and retry");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request: "
                + e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage()).sorted().toList());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail unreadable(HttpMessageNotReadableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Malformed JSON or unknown enum value");
    }

    private static ProblemDetail problem(HttpStatus status, String title, RuntimeException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        pd.setTitle(title);
        return pd;
    }
}
