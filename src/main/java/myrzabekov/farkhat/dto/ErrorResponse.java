package myrzabekov.farkhat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** DTO для стандартизации ответов об ошибках */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

  @JsonProperty("timestamp")
  @Builder.Default
  private LocalDateTime timestamp = LocalDateTime.now();

  @JsonProperty("status")
  private Integer status;

  @JsonProperty("error")
  private String error;

  @JsonProperty("message")
  private String message;

  @JsonProperty("path")
  private String path;

  /** Детали ошибок валидации */
  @JsonProperty("validation_errors")
  private List<ValidationError> validationErrors;

  /** Trace ID для отслеживания */
  @JsonProperty("trace_id")
  private String traceId;

  /** Вложенный класс для ошибок валидации */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class ValidationError {

    @JsonProperty("field")
    private String field;

    @JsonProperty("rejected_value")
    private Object rejectedValue;

    @JsonProperty("message")
    private String message;

    @Override
    public String toString() {
      return String.format("ValidationError{field='%s', message='%s'}", field, message);
    }
  }

  /** Создает ErrorResponse дляNotFoundException */
  public static ErrorResponse notFound(String message, String path) {
    return ErrorResponse.builder()
        .status(404)
        .error("Not Found")
        .message(message)
        .path(path)
        .build();
  }

  /** Создает ErrorResponse для BadRequestException */
  public static ErrorResponse badRequest(String message, String path) {
    return ErrorResponse.builder()
        .status(400)
        .error("Bad Request")
        .message(message)
        .path(path)
        .build();
  }

  /** Создает ErrorResponse для InternalServerError */
  public static ErrorResponse internalServerError(String message, String path) {
    return ErrorResponse.builder()
        .status(500)
        .error("Internal Server Error")
        .message(message)
        .path(path)
        .build();
  }

  /** Создает ErrorResponse для ValidationException */
  public static ErrorResponse validationError(
      String message, String path, List<ValidationError> errors) {
    return ErrorResponse.builder()
        .status(400)
        .error("Validation Failed")
        .message(message)
        .path(path)
        .validationErrors(errors)
        .build();
  }

  @Override
  public String toString() {
    return String.format(
        "ErrorResponse{status=%d, error='%s', message='%s', path='%s'}",
        status, error, message, path);
  }
}
