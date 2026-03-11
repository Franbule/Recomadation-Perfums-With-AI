package com.ejemplo.backfragance.infrastructure;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Parámetro faltante → 400
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParam(
            MissingServletRequestParameterException ex) {

        return ResponseEntity.badRequest().body(Map.of(
                "code", 400,
                "message", "El parámetro '" + ex.getParameterName() + "' es requerido"
        ));
    }

    // @Size, @NotNull fallaron → 422
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            ConstraintViolationException ex) {

        // Toma la primera violación encontrada
        var violation = ex.getConstraintViolations().iterator().next();
        String field = violation.getPropertyPath().toString();
        // Limpia el path — viene como "methodName.paramName", solo queremos "paramName"
        field = field.contains(".") ? field.substring(field.lastIndexOf(".") + 1) : field;

        return ResponseEntity.unprocessableEntity().body(Map.of(
                "code", 422,
                "message", "El valor del campo no cumple con las validaciones requeridas",
                "field", field,
                "detail", violation.getMessage()
        ));
    }

    // Cualquier otro error → 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericError(Exception ex) {

        return ResponseEntity.internalServerError().body(Map.of(
                "code", 500,
                "message", "Error interno del servidor. Intente más tarde"
        ));
    }
}