package com.dke.insurance.claims_fraud_detection.api;

import com.dke.insurance.claims_fraud_detection.domain.RuleViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Maps failures to RFC 9457 problem details with a stable "code". */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RuleViolationException.class)
    ProblemDetail onRuleViolation(RuleViolationException ex) {
        return problem(ex.getStatus(), "Fraud screening rule violated", ex.getCode(), ex.getMessage());
    }

    /** Two requests touched the same claim at once; the loser retries and sees the winner's result. */
    @ExceptionHandler({OptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    ProblemDetail onConcurrentUpdate(Exception ex) {
        return problem(HttpStatus.CONFLICT, "Concurrent update", "CONCURRENT_UPDATE",
                "The claim was updated by another request; retry");
    }

    private static ProblemDetail problem(HttpStatus status, String title, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setProperty("code", code);
        return problem;
    }
}
