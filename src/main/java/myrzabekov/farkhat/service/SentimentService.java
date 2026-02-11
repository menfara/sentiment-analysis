package myrzabekov.farkhat.service;

import myrzabekov.farkhat.dto.SentimentDto;
import myrzabekov.farkhat.entity.SentimentType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Сервис для работы с анализом тональности */
public interface SentimentService {

  /**
   * Анализирует тональность новости
   *
   * @param newsId идентификатор новости
   * @return результат анализа
   */
  SentimentDto analyzeNewsSentiment(Long newsId);

  /**
   * Получает анализ тональности для новости
   *
   * @param newsId идентификатор новости
   * @return результат анализа или null если анализ не проводился
   */
  SentimentDto getSentimentByNewsId(Long newsId);

  /**
   * Сохраняет результат анализа
   *
   * @param sentimentDto данные анализа
   * @return сохраненный результат
   */
  SentimentDto saveSentiment(SentimentDto sentimentDto);

  /**
   * Получает все анализы определенного типа
   *
   * @param type тип тональности
   * @return список анализов
   */
  List<SentimentDto> getSentimentsByType(SentimentType type);

  /**
   * Получает анализы в заданном диапазоне дат
   *
   * @param startDate начальная дата
   * @param endDate конечная дата
   * @return список анализов
   */
  List<SentimentDto> getSentimentsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

  /**
   * Получает анализы с высоким score (позитивные > threshold или негативные < -threshold)
   *
   * @param threshold порог (например, 0.5)
   * @return список сильных тональностей
   */
  List<SentimentDto> getStrongSentiments(double threshold);

  /**
   * Подсчитывает количество анализов по типу
   *
   * @param type тип тональности
   * @return количество
   */
  long countByType(SentimentType type);

  /**
   * Вычисляет среднюю оценку по типу
   *
   * @param type тип тональности
   * @return средняя оценка
   */
  Double getAverageScoreByType(SentimentType type);

  /**
   * Получает распределение по типам тональности
   *
   * @return Map<тип, количество>
   */
  Map<SentimentType, Long> getSentimentDistribution();

  /**
   * Пересчитывает анализ для новости (перезапускает анализ)
   *
   * @param newsId идентификатор новости
   * @return обновленный результат
   */
  SentimentDto reanalyzeNews(Long newsId);

  /**
   * Удаляет анализ для новости
   *
   * @param newsId идентификатор новости
   */
  void deleteSentimentByNewsId(Long newsId);

  /**
   * Проверяет, проведен ли анализ для новости
   *
   * @param newsId идентификатор новости
   * @return true если анализ существует
   */
  boolean existsByNewsId(Long newsId);
}
