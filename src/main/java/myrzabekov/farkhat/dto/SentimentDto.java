package myrzabekov.farkhat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.util.SentimentUtil;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SentimentDto {
  @JsonProperty("id")
  private Long id;

  @JsonProperty("news_id")
  private Long newsId;

  @JsonProperty("sentiment_type")
  private SentimentType sentimentType;

  @JsonProperty("score")
  private Double score;

  @JsonProperty("positive_words_count")
  private Integer positiveWordsCount;

  @JsonProperty("negative_words_count")
  private Integer negativeWordsCount;

  @JsonProperty("analyzed_at")
  private LocalDateTime analyzedAt;

  @JsonProperty("sentiment_strength")
  public String getSentimentStrength() {
    return SentimentUtil.getSentimentStrength(this.score);
  }

  @JsonProperty("positivity_percentage")
  public Double getPositivityPercentage() {
    return SentimentUtil.getPositivityPercentage(this.score);
  }

  public boolean isStrongSentiment() {
    return SentimentUtil.isStrongSentiment(this.score);
  }

  @Override
  public String toString() {
    return String.format(
        "SentimentDto{newsId=%d, type=%s, score=%.2f, strength='%s'}",
        newsId, sentimentType, score, getSentimentStrength());
  }
}
