package com.test.technical.ms_products.api.advice;

import com.test.technical.ms_products.api.dto.JsonApiError;
import com.test.technical.ms_products.api.dto.JsonApiErrorResponse;
import com.test.technical.ms_products.exception.BadRequestException;
import com.test.technical.ms_products.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<JsonApiErrorResponse> handleBadRequest(BadRequestException ex) {
        return buildError(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<JsonApiErrorResponse> handleNotFound(NotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<JsonApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        return buildError(HttpStatus.BAD_REQUEST, "Validation Error", detail);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<JsonApiErrorResponse> handleGeneric(Exception ex) {
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Unexpected error occurred"
        );
    }

    private ResponseEntity<JsonApiErrorResponse> buildError(
            HttpStatus status,
            String title,
            String detail
    ) {
        JsonApiError error = new JsonApiError(
                String.valueOf(status.value()),
                title,
                detail
        );

        return ResponseEntity
                .status(status)
                .body(new JsonApiErrorResponse(List.of(error)));
    }
}
