package myrzabekov.farkhat.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Глобальный обработчик исключений для всего REST API
 * Стандартизирует формат ответов об ошибках
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Обработка NewsNotFoundException (404)
   */
  @ExceptionHandler(NewsNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNewsNotFoundException(
      NewsNotFoundException ex, HttpServletRequest request) {

    String traceId = UUID.randomUUID().toString();
    log.error(
        "[TraceID: {}] NewsNotFoundException at {}: {}",
        traceId,
        request.getRequestURI(),
        ex.getMessage());

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.NOT_FOUND.value())
            .error(HttpStatus.NOT_FOUND.getReasonPhrase())
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
  }

  /**
   * Обработка ExternalApiException (502 Bad Gateway)
   */
  @ExceptionHandler(ExternalApiException.class)
  public ResponseEntity<ErrorResponse> handleExternalApiException(
      ExternalApiException ex, HttpServletRequest request) {

    String traceId = UUID.randomUUID().toString();
    log.error(
        "[TraceID: {}] ExternalApiException at {}: {}",
        traceId,
        request.getRequestURI(),
        ex.getMessage(),
        ex);

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_GATEWAY.value())
            .error("External API Error")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();

    return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(errorResponse);
  }

  /**
   * Обработка ошибок валидации (@Valid аннотации в контроллерах)
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
      MethodArgumentNotValidException ex, HttpServletRequest request) {

    String traceId = UUID.randomUUID().toString();
    log.warn(
        "[TraceID: {}] Validation error at {}: {} validation errors",
        traceId,
        request.getRequestURI(),
        ex.getBindingResult().getErrorCount());

    List<ErrorResponse.ValidationError> validationErrors = new ArrayList<>();
    for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
      validationErrors.add(
          ErrorResponse.ValidationError.builder()
              .field(fieldError.getField())
              .rejectedValue(fieldError.getRejectedValue())
              .message(fieldError.getDefaultMessage())
              .build());
    }

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Validation Failed")
            .message("Input validation failed. Please check the fields.")
            .path(request.getRequestURI())
            .validationErrors(validationErrors)
            .traceId(traceId)
            .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Обработка ConstraintViolationException (валидация параметров)
   */
  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolationException(
      ConstraintViolationException ex, HttpServletRequest request) {

    String traceId = UUID.randomUUID().toString();
    log.warn(
        "[TraceID: {}] Constraint violation at {}: {}",
        traceId,
        request.getRequestURI(),
        ex.getMessage());

    List<ErrorResponse.ValidationError> validationErrors = new ArrayList<>();
    for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
      String propertyPath = violation.getPropertyPath().toString();
      validationErrors.add(
          ErrorResponse.ValidationError.builder()
              .field(propertyPath)
              .rejectedValue(violation.getInvalidValue())
              .message(violation.getMessage())
              .build());
    }

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Constraint Violation")
            .message("Validation constraint violated")
            .path(request.getRequestURI())
            .validationErrors(validationErrors)
            .traceId(traceId)
            .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Обработка ошибок несоответствия типов (например, передача строки вместо числа)
   */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
      MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

    String traceId = UUID.randomUUID().toString();
    log.warn(
        "[TraceID: {}] Type mismatch at {}: parameter '{}' = '{}'",
        traceId,
        request.getRequestURI(),
        ex.getName(),
        ex.getValue());

    String message =
        String.format(
            "Invalid value '%s' for parameter '%s'. Expected type: %s",
            ex.getValue(), ex.getName(), ex.getRequiredType().getSimpleName());

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Type Mismatch")
            .message(message)
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Обработка IllegalArgumentException
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
      IllegalArgumentException ex, HttpServletRequest request) {

    String traceId = UUID.randomUUID().toString();
    log.warn(
        "[TraceID: {}] IllegalArgumentException at {}: {}",
        traceId,
        request.getRequestURI(),
        ex.getMessage());

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Bad Request")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Catch-all обработчик для всех неожиданных исключений
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGlobalException(
      Exception ex, HttpServletRequest request) {

    String traceId = UUID.randomUUID().toString();
    log.error(
        "[TraceID: {}] Unexpected exception at {}: {}",
        traceId,
        request.getRequestURI(),
        ex.getMessage(),
        ex);

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .error("Internal Server Error")
            .message("An unexpected error occurred. Please contact support with trace ID: " + traceId)
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
  }
}
