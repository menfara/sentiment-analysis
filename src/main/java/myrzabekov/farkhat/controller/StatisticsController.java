package myrzabekov.farkhat.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.StatisticsDto;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.service.StatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST контроллер для статистики и аналитики
 * Предоставляет агрегированные данные о новостях и их тональности
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

  private final StatisticsService statisticsService;

  /**
   * GET /api/statistics/daily - Получить статистику за день
   *
   * @return статистика за последние 24 часа
   */
  @GetMapping("/daily")
  public ResponseEntity<StatisticsDto> getDailyStatistics() {
    log.debug("GET /api/statistics/daily");

    StatisticsDto statistics = statisticsService.getDailyStatistics();

    log.info(
        "Daily statistics: {} news, {} analyzed, avg score: {}",
        statistics.getTotalNews(),
        statistics.getAnalyzedNews(),
        statistics.getAverageScore());

    return ResponseEntity.ok(statistics);
  }

  /**
   * GET /api/statistics/weekly - Получить статистику за неделю
   *
   * @return статистика за последние 7 дней
   */
  @GetMapping("/weekly")
  public ResponseEntity<StatisticsDto> getWeeklyStatistics() {
    log.debug("GET /api/statistics/weekly");

    StatisticsDto statistics = statisticsService.getWeeklyStatistics();

    log.info(
        "Weekly statistics: {} news, {} analyzed, avg score: {}",
        statistics.getTotalNews(),
        statistics.getAnalyzedNews(),
        statistics.getAverageScore());

    return ResponseEntity.ok(statistics);
  }

  /**
   * GET /api/statistics/monthly - Получить статистику за месяц
   *
   * @return статистика за последние 30 дней
   */
  @GetMapping("/monthly")
  public ResponseEntity<StatisticsDto> getMonthlyStatistics() {
    log.debug("GET /api/statistics/monthly");

    StatisticsDto statistics = statisticsService.getMonthlyStatistics();

    log.info(
        "Monthly statistics: {} news, {} analyzed, avg score: {}",
        statistics.getTotalNews(),
        statistics.getAnalyzedNews(),
        statistics.getAverageScore());

    return ResponseEntity.ok(statistics);
  }

  /**
   * GET /api/statistics/sentiment-distribution - Получить процентное распределение тональности
   *
   * @return процентное соотношение типов тональности
   */
  @GetMapping("/sentiment-distribution")
  public ResponseEntity<Map<SentimentType, Double>> getSentimentDistribution() {
    log.debug("GET /api/statistics/sentiment-distribution");

    Map<SentimentType, Double> distribution =
        statisticsService.getSentimentDistributionPercentage();

    log.info("Sentiment distribution (percentage): {}", distribution);

    return ResponseEntity.ok(distribution);
  }

  /**
   * GET /api/statistics/sources - Получить распределение новостей по источникам
   *
   * @return количество новостей по источникам
   */
  @GetMapping("/sources")
  public ResponseEntity<Map<String, Integer>> getSourceDistribution() {
    log.debug("GET /api/statistics/sources");

    Map<String, Integer> distribution = statisticsService.getSourceDistribution();

    log.info("Source distribution: {} sources", distribution.size());

    return ResponseEntity.ok(distribution);
  }

  /**
   * GET /api/statistics/top-sources - Получить топ источников
   *
   * @param limit количество источников (по умолчанию 10)
   * @return топ источников по количеству новостей
   */
  @GetMapping("/top-sources")
  public ResponseEntity<Map<String, Integer>> getTopSources(
      @RequestParam(defaultValue = "10") Integer limit) {

    log.debug("GET /api/statistics/top-sources - limit: {}", limit);

    Map<String, Integer> topSources = statisticsService.getTopSources(limit);

    log.info("Top {} sources retrieved", topSources.size());

    return ResponseEntity.ok(topSources);
  }

  /**
   * GET /api/statistics/system - Получить общую статистику системы
   *
   * @return системная статистика для дашборда
   */
  @GetMapping("/system")
  public ResponseEntity<StatisticsService.SystemStats> getSystemStatistics() {
    log.debug("GET /api/statistics/system");

    StatisticsService.SystemStats systemStats = statisticsService.getSystemStatistics();

    log.info(
        "System statistics: {} total news, {} analyzed",
        systemStats.totalNews(),
        systemStats.analyzedNews());

    return ResponseEntity.ok(systemStats);
  }

  /**
   * GET /api/statistics/coverage - Получить процент проанализированных новостей
   *
   * @return процент покрытия анализом (0-100)
   */
  @GetMapping("/coverage")
  public ResponseEntity<Double> getAnalysisCoverage() {
    log.debug("GET /api/statistics/coverage");

    Double coverage = statisticsService.getAnalysisCoveragePercentage();

    log.info("Analysis coverage: {}%", coverage);

    return ResponseEntity.ok(coverage);
  }
}
