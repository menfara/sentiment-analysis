package myrzabekov.farkhat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsCreateDto {
  @NotBlank(message = "Заголовок новости не может быть пустым")
  @Size(min = 10, max = 500, message = "Заголовок должен быть от 10 до 500 символов")
  @JsonProperty("title")
  private String title;

  @Size(max = 2000, message = "Описание не должно превышать 2000 символов")
  @JsonProperty("description")
  private String description;

  @JsonProperty("content")
  private String content;

  @NotBlank(message = "Источник новости обязателен")
  @Size(max = 100, message = "Название источника не должно превышать 100 символов")
  @JsonProperty("source")
  private String source;

  @NotBlank(message = "URL новости обязателен")
  @Size(max = 1000, message = "URL не должен превышать 1000 символов")
  @JsonProperty("url")
  private String url;

  @JsonProperty("image_url")
  private String imageUrl;

  @NotNull(message = "Дата публикации обязательна")
  @JsonProperty("published_at")
  private LocalDateTime publishedAt;

  public boolean isValidUrl() {
    return url != null && (url.startsWith("http://") || url.startsWith("https://"));
  }

  @Override
  public String toString() {
    return String.format("NewsCreateDto{title='%s', source='%s', url='%s'}", title, source, url);
  }
}
