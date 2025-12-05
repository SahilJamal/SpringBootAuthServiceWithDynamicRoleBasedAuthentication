package com.sahil.auth.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.net.URI;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleException(Exception ex) {
        ProblemDetail problem;

        // 404
        if (ex instanceof ResourceNotFoundException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
            problem.setTitle("Resource Not Found");
        }
        // 409
        else if (ex instanceof DuplicateResourceException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
            problem.setTitle("Duplicate Resource");
        }
        // 400
        else if (ex instanceof InvalidRequestException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
            problem.setTitle("Invalid Request");
        }
        // 400 (validation)
        else if (ex instanceof MethodArgumentNotValidException manvEx) {
            String msg = manvEx.getBindingResult().getFieldErrors().stream()
                    .map(e -> e.getField() + " " + e.getDefaultMessage())
                    .findFirst()
                    .orElse("Validation failed");
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, msg);
            problem.setTitle("Validation Error");
        }
        // 409
        else if (ex instanceof DataIntegrityViolationException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Database constraint violation");
            problem.setTitle("Data Integrity Violation");
        }
        // 401 - Authentication (invalid token, bad credentials, etc.)
        else if (ex instanceof AuthenticationException || ex instanceof BadCredentialsException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Authentication failed");
            problem.setTitle("Unauthorized");
        }
        // 403 - Access denied (method-level or request-level)
        else if (ex instanceof AccessDeniedException || ex instanceof AuthorizationDeniedException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "You do not have permission to perform this action");
            problem.setTitle("Forbidden");
        }
        // 401 - JWT validation
        else if (ex instanceof JwtValidationException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
            problem.setTitle("JWT Validation Failed");
        }
        // Default 500
        else {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
            problem.setTitle("Server Error");
        }

        // Enrich metadata
        problem.setProperty("exception", ex.getClass().getSimpleName());
        problem.setType(URI.create("about:blank"));

        return problem;
    }
}
