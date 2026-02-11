package myrzabekov.farkhat.kafka.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.NewsDto;
import myrzabekov.farkhat.dto.SentimentDto;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.kafka.KafkaTopics;
import myrzabekov.farkhat.service.SentimentService;
import myrzabekov.farkhat.util.SentimentAnalyzer;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Kafka Consumer для анализа тональности новостей
 * Критический компонент системы - обрабатывает новости асинхронно
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SentimentAnalyzerConsumer {

  private final SentimentService sentimentService;
  private final SentimentAnalyzer sentimentAnalyzer;

  /**
   * Прослушивает топик новостей и анализирует их тональность
   *
   * @param newsDto новость для анализа
   * @param partition номер партиции
   * @param offset offset сообщения
   */
  @KafkaListener(
      topics = KafkaTopics.NEWS_SENTIMENT_ANALYSIS,
      groupId = "${spring.kafka.consumer.group-id:sentiment-analyzer-group}",
      containerFactory = "kafkaListenerContainerFactory")
  public void consumeNews(
      @Payload NewsDto newsDto,
      @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
      @Header(KafkaHeaders.OFFSET) long offset) {

    log.info(
        "Received news from Kafka - ID: {}, Title: '{}', Partition: {}, Offset: {}",
        newsDto.getId(),
        newsDto.getTitle(),
        partition,
        offset);

    try {
      // Проверяем, не был ли уже проведен анализ
      if (sentimentService.existsByNewsId(newsDto.getId())) {
        log.info("Sentiment analysis already exists for news {}, skipping", newsDto.getId());
        return;
      }

      // Выполняем анализ тональности
      SentimentDto sentimentDto = analyzeSentiment(newsDto);

      // Сохраняем результат
      SentimentDto saved = sentimentService.saveSentiment(sentimentDto);

      log.info(
          "Successfully analyzed and saved sentiment for news {} - Type: {}, Score: {:.2f}",
          newsDto.getId(),
          saved.getSentimentType(),
          saved.getScore());

    } catch (Exception e) {
      log.error(
          "Failed to process sentiment analysis for news {} - Title: '{}'",
          newsDto.getId(),
          newsDto.getTitle(),
          e);

      // В production можно отправить в Dead Letter Topic
      // или сохранить ошибку для повторной обработки
      handleProcessingError(newsDto, e);
    }
  }

  /**
   * Анализирует тональность новости
   *
   * @param newsDto новость для анализа
   * @return результат анализа
   */
  private SentimentDto analyzeSentiment(NewsDto newsDto) {
    log.debug("Starting sentiment analysis for news {}", newsDto.getId());

    // Собираем текст для анализа из всех доступных полей
    String textToAnalyze = buildTextForAnalysis(newsDto);

    if (textToAnalyze == null || textToAnalyze.trim().isEmpty()) {
      log.warn("No text content found for news {}, using default neutral sentiment", newsDto.getId());
      return createNeutralSentiment(newsDto.getId());
    }

    // Выполняем анализ
    SentimentAnalyzer.SentimentResult result = sentimentAnalyzer.analyze(textToAnalyze);

    log.debug("Sentiment analysis result for news {}: {}", newsDto.getId(), result);

    // Преобразуем результат в DTO
    return SentimentDto.builder()
        .newsId(newsDto.getId())
        .sentimentType(result.type())
        .score(result.score())
        .positiveWordsCount(result.positiveCount())
        .negativeWordsCount(result.negativeCount())
        .analyzedAt(LocalDateTime.now())
        .build();
  }

  /**
   * Собирает текст для анализа из всех полей новости
   *
   * @param newsDto новость
   * @return объединенный текст
   */
  private String buildTextForAnalysis(NewsDto newsDto) {
    StringBuilder text = new StringBuilder();

    // Заголовок (наибольший вес)
    if (newsDto.getTitle() != null && !newsDto.getTitle().isEmpty()) {
      text.append(newsDto.getTitle()).append(". ");
      text.append(newsDto.getTitle()).append(". "); // Дублируем для веса
    }

    // Описание
    if (newsDto.getDescription() != null && !newsDto.getDescription().isEmpty()) {
      text.append(newsDto.getDescription()).append(". ");
    }

    // Основной контент
    if (newsDto.getContent() != null && !newsDto.getContent().isEmpty()) {
      text.append(newsDto.getContent());
    }

    return text.toString().trim();
  }

  /**
   * Создает нейтральную тональность по умолчанию
   *
   * @param newsId ID новости
   * @return нейтральная тональность
   */
  private SentimentDto createNeutralSentiment(Long newsId) {
    return SentimentDto.builder()
        .newsId(newsId)
        .sentimentType(SentimentType.NEUTRAL)
        .score(0.0)
        .positiveWordsCount(0)
        .negativeWordsCount(0)
        .analyzedAt(LocalDateTime.now())
        .build();
  }

  /**
   * Обработка ошибок при анализе
   *
   * @param newsDto новость, при обработке которой произошла ошибка
   * @param exception исключение
   */
  private void handleProcessingError(NewsDto newsDto, Exception exception) {
    // Логируем подробности
    log.error(
        "Error details - News ID: {}, Source: {}, Published: {}",
        newsDto.getId(),
        newsDto.getSource(),
        newsDto.getPublishedAt(),
        exception);

    // TODO: В production можно реализовать:
    // 1. Отправку в Dead Letter Topic для ручной обработки
    // 2. Сохранение в таблицу failed_processing
    // 3. Отправку уведомления администратору
    // 4. Метрики для мониторинга

    // Пример: можно попробовать сохранить нейтральную тональность
    // чтобы новость не оставалась совсем без анализа
    try {
      SentimentDto fallbackSentiment = createNeutralSentiment(newsDto.getId());
      sentimentService.saveSentiment(fallbackSentiment);
      log.info("Saved fallback neutral sentiment for failed news {}", newsDto.getId());
    } catch (Exception fallbackException) {
      log.error("Failed to save fallback sentiment for news {}", newsDto.getId(), fallbackException);
    }
  }
}
