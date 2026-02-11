package myrzabekov.farkhat.service;

import myrzabekov.farkhat.dto.StatisticsDto;
import myrzabekov.farkhat.entity.SentimentType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Сервис для генерации статистики и аналитики */
public interface StatisticsService {

  /**
   * Получает статистику за день
   *
   * @return статистика
   */
  StatisticsDto getDailyStatistics();

  /**
   * Получает статистику за неделю
   *
   * @return статистика
   */
  StatisticsDto getWeeklyStatistics();

  /**
   * Получает статистику за месяц
   *
   * @return статистика
   */
  StatisticsDto getMonthlyStatistics();

  /**
   * Получает статистику за произвольный период
   *
   * @param startDate начальная дата
   * @param endDate конечная дата
   * @return статистика
   */
  StatisticsDto getStatistics(LocalDateTime startDate, LocalDateTime endDate);

  /**
   * Получает распределение тональности (процентное соотношение)
   *
   * @return Map<тип, процент>
   */
  Map<SentimentType, Double> getSentimentDistributionPercentage();

  /**
   * Получает распределение новостей по источникам
   *
   * @return Map<источник, количество>
   */
  Map<String, Integer> getSourceDistribution();

  /**
   * Получает распределение новостей по источникам за период
   *
   * @param startDate начальная дата
   * @param endDate конечная дата
   * @return Map<источник, количество>
   */
  Map<String, Integer> getSourceDistribution(LocalDateTime startDate, LocalDateTime endDate);

  /**
   * Получает топ N источников по количеству новостей
   *
   * @param limit количество источников
   * @return Map<источник, количество>
   */
  Map<String, Integer> getTopSources(int limit);

  /**
   * Получает среднюю тональность за период
   *
   * @param startDate начальная дата
   * @param endDate конечная дата
   * @return средний score
   */
  Double getAverageSentiment(LocalDateTime startDate, LocalDateTime endDate);

  /**
   * Получает динамику тональности (по дням)
   *
   * @param days количество дней назад
   * @return Map<дата, средняя тональность>
   */
  Map<LocalDateTime, Double> getSentimentTrend(int days);

  /**
   * Получает количество новостей по дням
   *
   * @param days количество дней назад
   * @return Map<дата, количество новостей>
   */
  Map<LocalDateTime, Integer> getNewsCountTrend(int days);

  /**
   * Получает самые позитивные новости за период
   *
   * @param startDate начальная дата
   * @param endDate конечная дата
   * @param limit количество новостей
   * @return список ID новостей
   */
  List<Long> getMostPositiveNews(LocalDateTime startDate, LocalDateTime endDate, int limit);

  /**
   * Получает самые негативные новости за период
   *
   * @param startDate начальная дата
   * @param endDate конечная дата
   * @param limit количество новостей
   * @return список ID новостей
   */
  List<Long> getMostNegativeNews(LocalDateTime startDate, LocalDateTime endDate, int limit);

  /**
   * Получает процент проанализированных новостей
   *
   * @return процент (0-100)
   */
  Double getAnalysisCoveragePercentage();

  /**
   * Получает общую статистику системы (для дашборда)
   *
   * @return общая статистика
   */
  SystemStats getSystemStatistics();

  /** Класс для общей статистики системы */
  record SystemStats(
      long totalNews,
      long analyzedNews,
      long unanalyzedNews,
      Double averageSentiment,
      Map<SentimentType, Long> sentimentDistribution,
      LocalDateTime oldestNewsDate,
      LocalDateTime newestNewsDate) {

    @Override
    public String toString() {
      return String.format(
          "SystemStats{total=%d, analyzed=%d, avgSentiment=%.2f}",
          totalNews, analyzedNews, averageSentiment);
    }
  }
}
