package com.cbh.tomatobook.exception;

import com.cbh.tomatobook.dto.ErrorResponse;
import com.cbh.tomatobook.dto.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice   // Combines @ControllerAdvice + @ResponseBody
public class GlobalExceptionHandler {

    /** Handle custom business exceptions */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<?>> handleBusiness(BusinessException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(ex.getMessage()));
    }

    /** Handle validation errors (JSR-303 / Spring MVC) */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        // Collect field error messages
        String msg = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse(ex.getMessage());
        ErrorResponse body = new ErrorResponse(400, "Validation failed", msg);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(body);
    }

    /** Handle authentication failures (Spring Security AuthenticationException) */
    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuth(org.springframework.security.core.AuthenticationException ex) {
        ErrorResponse body = new ErrorResponse(401, "Authentication failed", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(body);
    }

    /** Handle all uncaught exceptions */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception ex) {
        // Optionally log the error: logger.error("Unexpected error", ex);
        ErrorResponse body = new ErrorResponse(500, "Internal server error", null);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(body);
    }
}
