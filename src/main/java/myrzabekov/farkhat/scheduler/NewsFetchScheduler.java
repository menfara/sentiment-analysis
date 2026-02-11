package myrzabekov.farkhat.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.NewsCreateDto;
import myrzabekov.farkhat.dto.NewsDto;
import myrzabekov.farkhat.kafka.producer.NewsProducer;
import myrzabekov.farkhat.service.NewsApiService;
import myrzabekov.farkhat.service.NewsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Планировщик для автоматического получения новостей
 * Настраивается через application.yml (scheduler.*)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NewsFetchScheduler {

  private final NewsApiService newsApiService;
  private final NewsService newsService;
  private final NewsProducer newsProducer;

  @Value("${scheduler.cleanup.retention-days:90}")
  private int retentionDays;

  private static final DateTimeFormatter TIME_FORMATTER = 
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  /**
   * Автоматически получает новости
   * Интервал и начальная задержка настраиваются в application.yml
   * Можно отключить через scheduler.news-fetch.enabled=false
   */
  @Scheduled(
      fixedDelayString = "${scheduler.news-fetch.fixed-delay:600000}",
      initialDelayString = "${scheduler.news-fetch.initial-delay:60000}")
  @ConditionalOnProperty(value = "scheduler.news-fetch.enabled", havingValue = "true", matchIfMissing = true)
  public void fetchLatestNews() {
    String startTime = LocalDateTime.now().format(TIME_FORMATTER);
    
    log.info("========================================");
    log.info("Starting scheduled news fetch at {}", startTime);
    log.info("========================================");

    try {
      // Получаем последние новости из внешнего API
      List<NewsCreateDto> fetchedNews = newsApiService.fetchLatestNews();
      
      if (fetchedNews == null || fetchedNews.isEmpty()) {
        log.warn("No news fetched from external API");
        return;
      }

      log.info("Fetched {} news articles from external API", fetchedNews.size());

      // Фильтруем дубликаты и сохраняем
      List<NewsDto> savedNews = processFetchedNews(fetchedNews);

      // Отправляем в Kafka для анализа
      if (!savedNews.isEmpty()) {
        sendToKafka(savedNews);
      }

      // Финальная статистика
      String endTime = LocalDateTime.now().format(TIME_FORMATTER);
      log.info("========================================");
      log.info("Scheduled fetch completed at {}", endTime);
      log.info("Summary: {} fetched, {} saved, {} duplicates skipped",
          fetchedNews.size(), 
          savedNews.size(), 
          fetchedNews.size() - savedNews.size());
      log.info("========================================");

    } catch (Exception e) {
      log.error("Error during scheduled news fetch", e);
      log.info("Scheduler will retry in 5 minutes");
    }
  }

  /**
   * Обрабатывает полученные новости: фильтрует дубликаты и сохраняет
   *
   * @param fetchedNews новости из внешнего API
   * @return список сохраненных новостей
   */
  private List<NewsDto> processFetchedNews(List<NewsCreateDto> fetchedNews) {
    List<NewsDto> savedNews = new ArrayList<>();
    int duplicateCount = 0;
    int errorCount = 0;

    for (NewsCreateDto newsCreateDto : fetchedNews) {
      try {
        // Проверяем на дубликаты по URL
        if (newsService.existsByUrl(newsCreateDto.getUrl())) {
          duplicateCount++;
          log.debug("Duplicate news skipped: {}", newsCreateDto.getTitle());
          continue;
        }

        // Сохраняем новость
        NewsDto saved = newsService.saveNews(newsCreateDto);
        savedNews.add(saved);
        
        log.debug("Saved news [ID={}]: {}", saved.getId(), saved.getTitle());

      } catch (Exception e) {
        errorCount++;
        log.error("Failed to save news: {}", newsCreateDto.getTitle(), e);
      }
    }

    log.info("Processing complete: {} saved, {} duplicates, {} errors",
        savedNews.size(), duplicateCount, errorCount);

    return savedNews;
  }

  /**
   * Отправляет новости в Kafka для асинхронного анализа тональности
   *
   * @param savedNews список новостей для анализа
   */
  private void sendToKafka(List<NewsDto> savedNews) {
    log.info("Sending {} news articles to Kafka for sentiment analysis", savedNews.size());

    try {
      newsProducer.sendAll(savedNews);
      log.info("Successfully queued {} news for sentiment analysis", savedNews.size());
    } catch (Exception e) {
      log.error("Failed to send news to Kafka", e);
      // Продолжаем работу - новости уже сохранены в БД
      // Можно будет проанализировать вручную позже
    }
  }

  /**
   * Дополнительный scheduler для сбора новостей по категориям
   * Настраивается через application.yml (scheduler.categorized-fetch)
   * По умолчанию ОТКЛЮЧЕН для экономии API лимитов
   */
  @Scheduled(cron = "${scheduler.categorized-fetch.cron:0 0 * * * *}")
  @ConditionalOnProperty(value = "scheduler.categorized-fetch.enabled", havingValue = "true", matchIfMissing = false)
  public void fetchNewsByCategories() {
    log.info("Starting hourly categorized news fetch");

    try {
      // Список категорий для мониторинга
      String[] categories = {"technology", "business", "science", "health"};
      int totalSaved = 0;

      for (String category : categories) {
        try {
          log.debug("Fetching news for category: {}", category);
          
          List<NewsCreateDto> categoryNews = newsApiService.fetchNewsByCategory(category);
          
          if (categoryNews != null && !categoryNews.isEmpty()) {
            List<NewsDto> saved = processFetchedNews(categoryNews);
            totalSaved += saved.size();
            
            if (!saved.isEmpty()) {
              newsProducer.sendAll(saved);
            }
          }
          
          // Небольшая задержка между категориями, чтобы не перегружать API
          Thread.sleep(2000);
          
        } catch (Exception e) {
          log.error("Failed to fetch news for category: {}", category, e);
        }
      }

      log.info("Hourly categorized fetch completed: {} total news saved", totalSaved);

    } catch (Exception e) {
      log.error("Error during hourly categorized news fetch", e);
    }
  }

  /**
   * Очистка старых новостей
   * Настраивается через application.yml (scheduler.cleanup)
   */
  @Scheduled(cron = "${scheduler.cleanup.cron:0 0 2 * * *}")
  @ConditionalOnProperty(value = "scheduler.cleanup.enabled", havingValue = "true", matchIfMissing = true)
  public void cleanupOldNews() {
    log.info("Starting cleanup of old news");

    try {
      // Удаляем новости старше N дней (из конфигурации)
      LocalDateTime cutoffDate = LocalDateTime.now().minusDays(retentionDays);
      
      log.info("Deleting news older than {} days (before {})", retentionDays, cutoffDate);
      
      long deletedCount = newsService.deleteOldNews(cutoffDate);
      
      log.info("Cleanup completed: {} old news articles deleted", deletedCount);

    } catch (Exception e) {
      log.error("Error during old news cleanup", e);
    }
  }
}
