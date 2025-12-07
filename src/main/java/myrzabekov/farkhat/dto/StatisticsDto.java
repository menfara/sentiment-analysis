package myrzabekov.farkhat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/** DTO для статистики новостей и анализа тональности */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatisticsDto {

  @JsonProperty("period")
  private String period; // "daily", "weekly", "monthly"

  @JsonProperty("start_date")
  private LocalDateTime startDate;

  @JsonProperty("end_date")
  private LocalDateTime endDate;

  @JsonProperty("total_news")
  private Integer totalNews;

  @JsonProperty("positive_count")
  private Integer positiveCount;

  @JsonProperty("negative_count")
  private Integer negativeCount;

  @JsonProperty("neutral_count")
  private Integer neutralCount;

  @JsonProperty("average_score")
  private Double averageScore;

  @JsonProperty("analyzed_news")
  private Integer analyzedNews;

  /** Распределение новостей по источникам */
  @JsonProperty("sources_distribution")
  private Map<String, Integer> sourcesDistribution;

  /** Получает процент позитивных новостей */
  @JsonProperty("positive_percentage")
  public Double getPositivePercentage() {
    if (analyzedNews == null || analyzedNews == 0) return 0.0;
    return (positiveCount * 100.0) / analyzedNews;
  }

  /** Получает процент негативных новостей */
  @JsonProperty("negative_percentage")
  public Double getNegativePercentage() {
    if (analyzedNews == null || analyzedNews == 0) return 0.0;
    return (negativeCount * 100.0) / analyzedNews;
  }

  /** Получает процент нейтральных новостей */
  @JsonProperty("neutral_percentage")
  public Double getNeutralPercentage() {
    if (analyzedNews == null || analyzedNews == 0) return 0.0;
    return (neutralCount * 100.0) / analyzedNews;
  }

  /** Получает процент проанализированных новостей */
  @JsonProperty("analysis_coverage")
  public Double getAnalysisCoverage() {
    if (totalNews == null || totalNews == 0) return 0.0;
    return (analyzedNews * 100.0) / totalNews;
  }

  /** Определяет общий настрой новостей */
  @JsonProperty("overall_mood")
  public String getOverallMood() {
    if (averageScore == null) return "Неопределенный";

    if (averageScore > 0.3) {
      return "Позитивный";
    } else if (averageScore < -0.3) {
      return "Негативный";
    } else {
      return "Нейтральный";
    }
  }

  @Override
  public String toString() {
    return String.format(
        "StatisticsDto{period='%s', total=%d, positive=%d, negative=%d, neutral=%d, avgScore=%.2f}",
        period, totalNews, positiveCount, negativeCount, neutralCount, averageScore);
  }
}
