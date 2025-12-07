package myrzabekov.farkhat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsDto {
  @JsonProperty("id")
  private Long id;

  @JsonProperty("title")
  private String title;

  @JsonProperty("description")
  private String description;

  @JsonProperty("content")
  private String content;

  @JsonProperty("source")
  private String source;

  @JsonProperty("url")
  private String url;

  @JsonProperty("image_url")
  private String imageUrl;

  @JsonProperty("published_at")
  private LocalDateTime publishedAt;

  @JsonProperty("created_at")
  private LocalDateTime createdAt;

  @JsonProperty("updated_at")
  private LocalDateTime updatedAt;

  /** Результат анализа тональности (может быть null, если анализ еще не проведен) */
  @JsonProperty("sentiment")
  private SentimentDto sentiment;

  /** Проверяет, был ли проведен анализ тональности */
  @JsonProperty("has_sentiment_analysis")
  public boolean hasSentimentAnalysis() {
    return sentiment != null;
  }

  /** Получает краткое описание (первые 200 символов) */
  public String getShortDescription() {
    if (description == null || description.length() <= 200) {
      return description;
    }
    return description.substring(0, 197) + "...";
  }

  /** Получает время с момента публикации (для отображения "5 часов назад") */
  public String getTimeAgo() {
    if (publishedAt == null) return "Неизвестно";

    LocalDateTime now = LocalDateTime.now();
    long hours = java.time.Duration.between(publishedAt, now).toHours();

    if (hours < 1) {
      long minutes = java.time.Duration.between(publishedAt, now).toMinutes();
      return minutes + " мин. назад";
    } else if (hours < 24) {
      return hours + " ч. назад";
    } else {
      long days = java.time.Duration.between(publishedAt, now).toDays();
      return days + " дн. назад";
    }
  }

  @Override
  public String toString() {
    return String.format(
        "NewsDto{id=%d, title='%s', source='%s', hasSentiment=%s}",
        id, title, source, hasSentimentAnalysis());
  }
}
