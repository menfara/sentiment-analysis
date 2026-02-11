package myrzabekov.farkhat.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.SentimentDto;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.service.SentimentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST контроллер для работы с анализом тональности
 * Предоставляет доступ к результатам sentiment analysis
 */
@Slf4j
@RestController
@RequestMapping("/api/sentiment")
@RequiredArgsConstructor
public class SentimentController {

  private final SentimentService sentimentService;

  /**
   * GET /api/sentiment/{newsId} - Получить анализ тональности для новости
   *
   * @param newsId идентификатор новости
   * @return результат анализа тональности или null если анализ еще не проведен
   */
  @GetMapping("/{newsId}")
  public ResponseEntity<SentimentDto> getSentimentByNewsId(@PathVariable Long newsId) {
    log.debug("GET /api/sentiment/{}", newsId);

    SentimentDto sentiment = sentimentService.getSentimentByNewsId(newsId);

    if (sentiment != null) {
      log.info(
          "Retrieved sentiment for news {}: type={}, score={}",
          newsId,
          sentiment.getSentimentType(),
          sentiment.getScore());
    } else {
      log.info("No sentiment analysis found for news {}", newsId);
    }

    return ResponseEntity.ok(sentiment);
  }

  /**
   * GET /api/sentiment/stats - Получить статистику распределения тональности
   *
   * @return распределение по типам тональности (количество)
   */
  @GetMapping("/stats")
  public ResponseEntity<Map<SentimentType, Long>> getSentimentStats() {
    log.debug("GET /api/sentiment/stats");

    Map<SentimentType, Long> distribution = sentimentService.getSentimentDistribution();

    long total = distribution.values().stream().mapToLong(Long::longValue).sum();
    log.info("Sentiment distribution - Total: {}, Distribution: {}", total, distribution);

    return ResponseEntity.ok(distribution);
  }

  /**
   * POST /api/sentiment/analyze/{newsId} - Принудительно запустить анализ тональности
   *
   * @param newsId идентификатор новости
   * @return результат анализа
   */
  @PostMapping("/analyze/{newsId}")
  public ResponseEntity<SentimentDto> analyzeNewsSentiment(@PathVariable Long newsId) {
    log.info("POST /api/sentiment/analyze/{}", newsId);

    SentimentDto sentiment = sentimentService.analyzeNewsSentiment(newsId);

    log.info(
        "Analyzed sentiment for news {}: type={}, score={}",
        newsId,
        sentiment.getSentimentType(),
        sentiment.getScore());

    return ResponseEntity.ok(sentiment);
  }

  /**
   * POST /api/sentiment/reanalyze/{newsId} - Пересчитать анализ тональности
   *
   * @param newsId идентификатор новости
   * @return обновленный результат анализа
   */
  @PostMapping("/reanalyze/{newsId}")
  public ResponseEntity<SentimentDto> reanalyzeSentiment(@PathVariable Long newsId) {
    log.info("POST /api/sentiment/reanalyze/{}", newsId);

    SentimentDto sentiment = sentimentService.reanalyzeNews(newsId);

    log.info(
        "Reanalyzed sentiment for news {}: type={}, score={}",
        newsId,
        sentiment.getSentimentType(),
        sentiment.getScore());

    return ResponseEntity.ok(sentiment);
  }

  /**
   * GET /api/sentiment/type/{type} - Получить все анализы определенного типа
   *
   * @param type тип тональности (POSITIVE, NEGATIVE, NEUTRAL)
   * @return список анализов данного типа
   */
  @GetMapping("/type/{type}")
  public ResponseEntity<Long> countByType(@PathVariable SentimentType type) {
    log.debug("GET /api/sentiment/type/{}", type);

    long count = sentimentService.countByType(type);

    log.info("Count of {} sentiment: {}", type, count);

    return ResponseEntity.ok(count);
  }
}
