package myrzabekov.farkhat.util;

public class SentimentUtil {

  private SentimentUtil() {}

  /** Определяет силу тональности по score */
  public static String getSentimentStrength(Double score) {
    if (score == null) return "Неизвестно";

    double absScore = Math.abs(score);

    if (absScore >= 0.7) {
      return "Очень сильная";
    } else if (absScore >= 0.4) {
      return "Сильная";
    } else if (absScore >= 0.2) {
      return "Умеренная";
    } else {
      return "Слабая";
    }
  }

  /** Вычисляет процент позитивности (0-100%) */
  public static Double getPositivityPercentage(Double score) {
    if (score == null) return null;
    return ((score + 1.0) / 2.0) * 100.0;
  }

  /** Проверяет, является ли тональность сильно выраженной */
  public static boolean isStrongSentiment(Double score) {
    return score != null && Math.abs(score) > 0.5;
  }
}
