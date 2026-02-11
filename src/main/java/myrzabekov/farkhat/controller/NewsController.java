package myrzabekov.farkhat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.ErrorResponse;
import myrzabekov.farkhat.dto.NewsCreateDto;
import myrzabekov.farkhat.dto.NewsDto;
import myrzabekov.farkhat.dto.PagedResponse;
import myrzabekov.farkhat.service.NewsApiService;
import myrzabekov.farkhat.service.NewsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * REST контроллер для управления новостями
 * Предоставляет CRUD операции и интеграцию с внешними API
 */
@Tag(name = "News", description = "Управление новостями и получение данных из внешних источников")
@Slf4j
@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
@Validated
public class NewsController {

  private final NewsService newsService;
  private final NewsApiService newsApiService;
  private final myrzabekov.farkhat.kafka.producer.NewsProducer newsProducer;

  /**
   * GET /api/news - Получить список новостей с пагинацией
   *
   * @param page номер страницы (по умолчанию 0)
   * @param size размер страницы (по умолчанию 10, максимум 100)
   * @param sort поле для сортировки (по умолчанию publishedAt,desc)
   * @return пагинированный список новостей
   */
  @Operation(
      summary = "Получить список новостей",
      description = "Возвращает пагинированный список всех новостей с возможностью сортировки")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Успешно получен список новостей",
          content = @Content(schema = @Schema(implementation = PagedResponse.class))),
      @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping
  public ResponseEntity<PagedResponse<NewsDto>> getAllNews(
      @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
      @RequestParam(defaultValue = "0") @Min(0) Integer page,
      @Parameter(description = "Количество элементов на странице", example = "10")
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size,
      @Parameter(description = "Поле и направление сортировки", example = "publishedAt,desc")
      @RequestParam(defaultValue = "publishedAt,desc") String sort) {

    log.debug("GET /api/news - page: {}, size: {}, sort: {}", page, size, sort);

    // Парсим параметр сортировки
    String[] sortParams = sort.split(",");
    String sortField = sortParams[0];
    Sort.Direction direction =
        sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc")
            ? Sort.Direction.ASC
            : Sort.Direction.DESC;

    Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
    Page<NewsDto> newsPage = newsService.getAllNews(pageable);

    PagedResponse<NewsDto> response = PagedResponse.of(newsPage);

    log.info(
        "Retrieved {} news articles (page {}/{})",
        newsPage.getNumberOfElements(),
        page,
        newsPage.getTotalPages());

    return ResponseEntity.ok(response);
  }

  /**
   * GET /api/news/{id} - Получить новость по ID
   *
   * @param id идентификатор новости
   * @return новость
   */
  @GetMapping("/{id}")
  public ResponseEntity<NewsDto> getNewsById(@PathVariable Long id) {
    log.debug("GET /api/news/{}", id);

    NewsDto news = newsService.getNewsById(id);

    log.info("Retrieved news: {}", news.getTitle());

    return ResponseEntity.ok(news);
  }

  /**
   * GET /api/news/search - Поиск новостей по ключевому слову
   *
   * @param keyword ключевое слово для поиска
   * @return список найденных новостей
   */
  @GetMapping("/search")
  public ResponseEntity<List<NewsDto>> searchNews(
      @RequestParam(required = true) String keyword) {

    log.debug("GET /api/news/search - keyword: {}", keyword);

    if (keyword == null || keyword.trim().isEmpty()) {
      log.warn("Empty search keyword provided");
      return ResponseEntity.ok(new ArrayList<>());
    }

    List<NewsDto> news = newsService.searchNewsByTitle(keyword);

    log.info("Found {} news articles for keyword: '{}'", news.size(), keyword);

    return ResponseEntity.ok(news);
  }

  /**
   * POST /api/news/fetch - Вручную запустить получение новостей из внешнего API
   *
   * @param keyword ключевое слово для поиска (опционально)
   * @param category категория новостей (опционально)
   * @param source источник новостей (опционально)
   * @param limit максимальное количество новостей (по умолчанию 10)
   * @return список полученных и сохраненных новостей
   */
  @PostMapping("/fetch")
  public ResponseEntity<List<NewsDto>> fetchNews(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) String category,
      @RequestParam(required = false) String source,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer limit) {

    log.info(
        "POST /api/news/fetch - keyword: {}, category: {}, source: {}, limit: {}",
        keyword,
        category,
        source,
        limit);

    // Получаем новости из внешнего API
    List<NewsCreateDto> fetchedNews =
        newsApiService.fetchNews(keyword, category, source, limit);

    log.info("Fetched {} news articles from external API", fetchedNews.size());

    // Сохраняем новости и исключаем дубликаты
    List<NewsDto> savedNews = new ArrayList<>();
    int duplicateCount = 0;

    for (NewsCreateDto newsCreateDto : fetchedNews) {
      try {
        // Проверяем на дубликаты по URL
        if (!newsService.existsByUrl(newsCreateDto.getUrl())) {
          NewsDto saved = newsService.saveNews(newsCreateDto);
          savedNews.add(saved);
          log.debug("Saved news: {}", saved.getTitle());
        } else {
          duplicateCount++;
          log.debug("Duplicate news skipped: {}", newsCreateDto.getUrl());
        }
      } catch (Exception e) {
        log.error("Failed to save news: {}", newsCreateDto.getTitle(), e);
      }
    }

    log.info(
        "Saved {} new articles, skipped {} duplicates", savedNews.size(), duplicateCount);

    // Отправляем новости в Kafka для асинхронного анализа тональности
    if (!savedNews.isEmpty()) {
      log.info("Sending {} news articles to Kafka for sentiment analysis", savedNews.size());
      
      try {
        newsProducer.sendAll(savedNews);
        log.debug("Successfully queued all news for sentiment analysis");
      } catch (Exception e) {
        log.error("Failed to send news to Kafka, but news were saved successfully", e);
        // Продолжаем работу даже если Kafka недоступна
      }
    }

    // Возвращаем 201 Created если новости были сохранены, иначе 200 OK
    if (!savedNews.isEmpty()) {
      return ResponseEntity.status(HttpStatus.CREATED).body(savedNews);
    } else {
      return ResponseEntity.ok(savedNews);
    }
  }

  /**
   * GET /api/news/latest - Получить последние N новостей
   *
   * @param limit количество новостей (по умолчанию 10)
   * @return список последних новостей
   */
  @GetMapping("/latest")
  public ResponseEntity<List<NewsDto>> getLatestNews(
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer limit) {

    log.debug("GET /api/news/latest - limit: {}", limit);

    List<NewsDto> news = newsService.getLatestNews(limit);

    log.info("Retrieved {} latest news articles", news.size());

    return ResponseEntity.ok(news);
  }

  /**
   * GET /api/news/count - Получить общее количество новостей
   *
   * @return количество новостей
   */
  @GetMapping("/count")
  public ResponseEntity<Long> getNewsCount() {
    log.debug("GET /api/news/count");

    long count = newsService.countAllNews();

    log.info("Total news count: {}", count);

    return ResponseEntity.ok(count);
  }
}
