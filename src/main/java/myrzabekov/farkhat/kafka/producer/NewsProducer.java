package myrzabekov.farkhat.kafka.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.NewsDto;
import myrzabekov.farkhat.kafka.KafkaTopics;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Producer для отправки новостей в Kafka для анализа тональности
 * Асинхронная отправка с обработкой успеха/ошибок
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NewsProducer {

  private final KafkaTemplate<String, NewsDto> kafkaTemplate;

  /**
   * Отправляет новость в Kafka топик для анализа тональности
   *
   * @param news новость для анализа
   */
  public void send(NewsDto news) {
    if (news == null || news.getId() == null) {
      log.warn("Attempted to send null news or news without ID to Kafka");
      return;
    }

    try {
      String key = String.valueOf(news.getId());
      
      log.debug("Sending news {} to Kafka topic: {}", news.getId(), KafkaTopics.NEWS_SENTIMENT_ANALYSIS);

      // Асинхронная отправка
      CompletableFuture<SendResult<String, NewsDto>> future =
          kafkaTemplate.send(KafkaTopics.NEWS_SENTIMENT_ANALYSIS, key, news);

      // Обработка результата
      future.whenComplete((result, exception) -> {
        if (exception != null) {
          handleFailure(news, exception);
        } else {
          handleSuccess(news, result);
        }
      });

    } catch (Exception e) {
      log.error("Unexpected error sending news {} to Kafka", news.getId(), e);
    }
  }

  /**
   * Отправляет несколько новостей в Kafka
   *
   * @param newsList список новостей
   */
  public void sendAll(Iterable<NewsDto> newsList) {
    if (newsList == null) {
      log.warn("Attempted to send null news list to Kafka");
      return;
    }

    int count = 0;
    for (NewsDto news : newsList) {
      send(news);
      count++;
    }

    log.info("Sent {} news articles to Kafka for sentiment analysis", count);
  }

  /**
   * Обработка успешной отправки
   */
  private void handleSuccess(NewsDto news, SendResult<String, NewsDto> result) {
    var metadata = result.getRecordMetadata();
    
    log.info(
        "Successfully sent news {} to Kafka - Topic: {}, Partition: {}, Offset: {}",
        news.getId(),
        metadata.topic(),
        metadata.partition(),
        metadata.offset());
  }

  /**
   * Обработка ошибки отправки
   */
  private void handleFailure(NewsDto news, Throwable exception) {
    log.error(
        "Failed to send news {} to Kafka - Title: '{}'",
        news.getId(),
        news.getTitle(),
        exception);

    // TODO: Можно добавить логику отправки в Dead Letter Queue
    // или сохранение в БД для повторной попытки позже
  }

  /**
   * Отправляет сообщение с дополнительными заголовками
   *
   * @param news новость
   * @param sourceInfo информация об источнике (например, "manual_fetch", "scheduler")
   */
  public void sendWithSource(NewsDto news, String sourceInfo) {
    if (news == null || news.getId() == null) {
      log.warn("Attempted to send null news or news without ID to Kafka");
      return;
    }

    try {
      String key = String.valueOf(news.getId());
      
      log.debug(
          "Sending news {} to Kafka with source: {} - Topic: {}",
          news.getId(),
          sourceInfo,
          KafkaTopics.NEWS_SENTIMENT_ANALYSIS);

      var future = kafkaTemplate.send(KafkaTopics.NEWS_SENTIMENT_ANALYSIS, key, news);

      future.whenComplete((result, exception) -> {
        if (exception != null) {
          log.error("Failed to send news {} from source: {}", news.getId(), sourceInfo, exception);
        } else {
          log.info("Successfully sent news {} from source: {}", news.getId(), sourceInfo);
        }
      });

    } catch (Exception e) {
      log.error("Unexpected error sending news {} with source {}", news.getId(), sourceInfo, e);
    }
  }
}
