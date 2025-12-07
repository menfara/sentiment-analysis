package myrzabekov.farkhat.util;

import myrzabekov.farkhat.entity.SentimentType;

import java.util.Map;

/**
 * Интерфейс для анализаторов тональности текста Позволяет легко переключаться между различными
 * реализациями
 */
public interface SentimentAnalyzer {

  /** Результат анализа тональности */
  record SentimentResult(
      double score, SentimentType type, int positiveCount, int negativeCount, int totalWords) {

    @Override
    public String toString() {
      return String.format(
          "SentimentResult{score=%.2f, type=%s, pos=%d, neg=%d, total=%d}",
          score, type, positiveCount, negativeCount, totalWords);
    }
  }

  /**
   * Анализирует тональность текста
   *
   * @param text текст для анализа
   * @return результат анализа
   */
  SentimentResult analyze(String text);

  /**
   * Проверяет, содержит ли текст эмоционально окрашенные слова
   *
   * @param text текст для проверки
   * @return true если содержит эмоциональный контент
   */
  boolean hasEmotionalContent(String text);

  /**
   * Получает информацию о реализации анализатора
   *
   * @return название и версия анализатора
   */
  String getAnalyzerInfo();

  /**
   * Получает статистику словарей/моделей
   *
   * @return статистика
   */
  Map<String, Integer> getStatistics();
}
