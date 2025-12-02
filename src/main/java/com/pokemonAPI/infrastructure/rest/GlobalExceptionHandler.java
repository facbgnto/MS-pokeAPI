package com.pokemonAPI.infrastructure.rest;

import com.pokemonAPI.domain.exception.InvalidParameterException;
import com.pokemonAPI.domain.exception.PokeApiException;
import com.pokemonAPI.domain.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.apache.camel.CamelExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // --------- 404 NOT FOUND ----------
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
        log.warn("404 - {}", ex.getMessage());
        ErrorResponse error = buildError("NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // --------- 400 BAD REQUEST ----------
    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<ErrorResponse> handleInvalidParameter(InvalidParameterException ex) {
        log.warn("400 - Invalid parameter: {}", ex.getMessage());
        ErrorResponse error = buildError("INVALID_PARAMETER", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = String.format(
                "El parámetro '%s' con valor '%s' no tiene el tipo esperado",
                ex.getName(),
                ex.getValue()
        );
        log.warn("400 - Type mismatch: {}", message);
        ErrorResponse error = buildError("TYPE_MISMATCH", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
        log.warn("400 - Malformed request body: {}", ex.getMessage());
        ErrorResponse error = buildError("MALFORMED_REQUEST", "El cuerpo de la petición no es válido");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> String.format("%s: %s", err.getField(), err.getDefaultMessage()))
                .collect(Collectors.joining(" | "));

        if (message.isBlank()) {
            message = "Datos no válidos";
        }

        log.warn("400 - Validation error: {}", message);
        ErrorResponse error = buildError("VALIDATION_ERROR", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining(" | "));

        log.warn("400 - Constraint violation: {}", message);
        ErrorResponse error = buildError("CONSTRAINT_VIOLATION", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // --------- ERRORES DESDE POKEAPI / CAMEL ----------

    @ExceptionHandler(PokeApiException.class)
    public ResponseEntity<ErrorResponse> handlePokeApi(PokeApiException ex) {
        log.error("Error al consumir PokeAPI: {}", ex.getMessage(), ex);
        ErrorResponse error = buildError("POKEAPI_ERROR", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Cuando llamas vía Camel (ProducerTemplate), las excepciones de la route
     * llegan envueltas en CamelExecutionException. Aquí des-envolvemos:
     *  - ResourceNotFoundException -> 404
     *  - PokeApiException          -> 500 (o 503 si quieres)
     */
    @ExceptionHandler(CamelExecutionException.class)
    public ResponseEntity<ErrorResponse> handleCamelExecution(CamelExecutionException ex) {
        Throwable cause = ex.getCause();

        if (cause instanceof ResourceNotFoundException rnf) {
            log.warn("404 (Camel) - {}", rnf.getMessage());
            ErrorResponse error = buildError("NOT_FOUND", rnf.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        if (cause instanceof PokeApiException pae) {
            log.error("Error PokeAPI (Camel) - {}", pae.getMessage(), pae);
            ErrorResponse error = buildError("POKEAPI_ERROR", pae.getMessage());
            // Si prefieres 503, cambia INTERNAL_SERVER_ERROR por SERVICE_UNAVAILABLE
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }

        log.error("Error inesperado desde Camel", ex);
        ErrorResponse error = buildError("INTERNAL_ERROR", "Error interno del servidor");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    // --------- 500 INTERNAL SERVER ERROR (cualquier otro) ----------
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, WebRequest request) {
        // Por si llegara algo con cause = ResourceNotFoundException y no pasó por el handler de Camel
        if (ex.getCause() instanceof ResourceNotFoundException rnf) {
            log.warn("404 (genérico) - {}", rnf.getMessage());
            ErrorResponse error = buildError("NOT_FOUND", rnf.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        log.error("500 - Internal server error", ex);
        ErrorResponse error = buildError("INTERNAL_ERROR", "Error interno del servidor");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    // --------- Helper ----------
    private ErrorResponse buildError(String code, String message) {
        return new ErrorResponse(code, message);
    }
}
