package myrzabekov.farkhat.service.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.NewsCreateDto;
import myrzabekov.farkhat.exception.ExternalApiException;
import myrzabekov.farkhat.service.NewsApiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Реализация сервиса для интеграции с GNews API Документация API: <a href="https://gnews.io/docs/v4">...</a> */
@Slf4j
@Service
@RequiredArgsConstructor
public class NewsApiServiceImpl implements NewsApiService {

  private final RestTemplate restTemplate;

  @Value("${gnews.api.key:}")
  private String apiKey;

  @Value("${gnews.api.base-url:https://gnews.io/api/v4}")
  private String baseUrl;

  @Value("${gnews.api.default-lang:en}")
  private String defaultLanguage;

  @Value("${gnews.api.default-country:us}")
  private String defaultCountry;

  @Value("${gnews.api.max-results:10}")
  private int maxResults;

  @Value("${gnews.api.daily-limit:100}")
  private int dailyLimit;

  // Счетчик запросов (сбрасывается ежедневно)
  private final AtomicInteger requestsToday = new AtomicInteger(0);
  private LocalDateTime lastResetDate = LocalDateTime.now();

  @Override
  public List<NewsCreateDto> fetchLatestNews() {
    log.info("Fetching latest news from GNews API");

    checkApiKeyConfigured();
    checkRateLimit();

    String url =
        buildUrl(
            "/search",
            builder ->
                builder
                    .queryParam("q", "world")
                    .queryParam("lang", defaultLanguage)
                    .queryParam("max", maxResults));

    return executeRequest(url, "latest news");
  }

  @Override
  public List<NewsCreateDto> fetchNewsByCategory(String category) {
    log.info("Fetching news by category: {}", category);

    checkApiKeyConfigured();
    checkRateLimit();

    if (category == null || category.trim().isEmpty()) {
      throw new IllegalArgumentException("Category cannot be empty");
    }

    String url =
        buildUrl(
            "/top-headlines",
            builder ->
                builder
                    .queryParam("category", category.toLowerCase())
                    .queryParam("lang", defaultLanguage)
                    .queryParam("max", maxResults));

    return executeRequest(url, "category: " + category);
  }

  @Override
  public List<NewsCreateDto> fetchNewsByKeyword(String keyword) {
    log.info("Fetching news by keyword: {}", keyword);

    checkApiKeyConfigured();
    checkRateLimit();

    if (keyword == null || keyword.trim().isEmpty()) {
      throw new IllegalArgumentException("Keyword cannot be empty");
    }

    String url =
        buildUrl(
            "/search",
            builder ->
                builder
                    .queryParam("q", keyword.trim())
                    .queryParam("lang", defaultLanguage)
                    .queryParam("max", maxResults));

    return executeRequest(url, "keyword: " + keyword);
  }

  @Override
  public List<NewsCreateDto> fetchNewsBySource(String source) {
    log.info("Fetching news by source: {}", source);

    checkApiKeyConfigured();
    checkRateLimit();

    if (source == null || source.trim().isEmpty()) {
      throw new IllegalArgumentException("Source cannot be empty");
    }

    // GNews не поддерживает фильтр по источнику напрямую,
    // используем поиск по источнику в запросе
    String url =
        buildUrl(
            "/search",
            builder ->
                builder
                    .queryParam("q", "site:" + source)
                    .queryParam("lang", defaultLanguage)
                    .queryParam("max", maxResults));

    return executeRequest(url, "source: " + source);
  }

  @Override
  public List<NewsCreateDto> fetchTopHeadlines(String country) {
    log.info("Fetching top headlines for country: {}", country);

    checkApiKeyConfigured();
    checkRateLimit();

    String countryCode = country != null ? country.toLowerCase() : defaultCountry;

    String url =
        buildUrl(
            "/top-headlines",
            builder ->
                builder
                    .queryParam("country", countryCode)
                    .queryParam("lang", defaultLanguage)
                    .queryParam("max", maxResults));

    return executeRequest(url, "top headlines: " + countryCode);
  }

  @Override
  public List<NewsCreateDto> fetchNews(String keyword, String category, String source, int limit) {
    log.info(
        "Fetching news with filters: keyword={}, category={}, source={}, limit={}",
        keyword,
        category,
        source,
        limit);

    checkApiKeyConfigured();
    checkRateLimit();

    // Определяем endpoint
    String endpoint = (category != null && !category.isEmpty()) ? "/top-headlines" : "/search";

    // Строим query
    StringBuilder query = new StringBuilder();
    if (keyword != null && !keyword.isEmpty()) {
      query.append(keyword);
    }
    if (source != null && !source.isEmpty()) {
      if (!query.isEmpty()) query.append(" ");
      query.append("site:").append(source);
    }
    if (query.isEmpty()) {
      query.append("world");
    }

    String url =
        buildUrl(
            endpoint,
            builder -> {
              UriComponentsBuilder b =
                  builder
                      .queryParam("q", query.toString())
                      .queryParam("lang", defaultLanguage)
                      .queryParam("max", Math.min(limit, maxResults));

              if (category != null && !category.isEmpty()) {
                b.queryParam("category", category);
              }

              return b;
            });

    return executeRequest(url, "combined filters");
  }

  @Override
  public boolean isApiAvailable() {
    log.debug("Checking GNews API availability");

    if (isApiKeyConfigured()) {
      log.warn("API key is not configured");
      return false;
    }

    try {
      String url =
          buildUrl("/search", builder -> builder.queryParam("q", "test").queryParam("max", 1));

      ResponseEntity<GNewsResponse> response =
          restTemplate.exchange(url, HttpMethod.GET, createHttpEntity(), GNewsResponse.class);

      boolean available = response.getStatusCode() == HttpStatus.OK;
      log.debug("API availability check result: {}", available);

      return available;

    } catch (Exception e) {
      log.error("API availability check failed", e);
      return false;
    }
  }

  @Override
  public String getApiInfo() {
    return String.format(
        "GNews API v4 (Language: %s, Country: %s, Max Results: %d)",
        defaultLanguage, defaultCountry, maxResults);
  }

  @Override
  public ApiUsageStats getUsageStats() {
    resetCounterIfNeeded();

    int today = requestsToday.get();
    int remaining = Math.max(0, dailyLimit - today);

    ApiUsageStats stats = new ApiUsageStats(today, dailyLimit, remaining);

    log.debug("API usage stats: {}", stats);

    return stats;
  }

  /** Выполняет HTTP запрос к API и обрабатывает ответ */
  private List<NewsCreateDto> executeRequest(String url, String context) {
    try {
      log.debug("Making request to: {}", url);

      ResponseEntity<GNewsResponse> response =
          restTemplate.exchange(url, HttpMethod.GET, createHttpEntity(), GNewsResponse.class);

      incrementRequestCounter();

      if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
        GNewsResponse body = response.getBody();

        log.info("Successfully fetched {} articles for {}", body.getTotalArticles(), context);

        return convertToNewsCreateDto(body.getArticles());
      } else {
        log.warn("Empty response from API for {}", context);
        return Collections.emptyList();
      }

    } catch (HttpClientErrorException e) {
      handleClientError(e, context);
      throw new ExternalApiException("Failed to fetch news: " + e.getMessage(), e);
    } catch (HttpServerErrorException e) {
      handleServerError(e, context);
      throw new ExternalApiException("API server error: " + e.getMessage(), e);
    } catch (Exception e) {
      log.error("Unexpected error fetching news for {}", context, e);
      throw new ExternalApiException("Unexpected error: " + e.getMessage(), e);
    }
  }

  /** Конвертирует статьи API в DTO */
  private List<NewsCreateDto> convertToNewsCreateDto(List<GNewsArticle> articles) {
    if (articles == null || articles.isEmpty()) {
      return Collections.emptyList();
    }

    List<NewsCreateDto> newsList = new ArrayList<>();

    for (GNewsArticle article : articles) {
      try {
        NewsCreateDto dto =
            NewsCreateDto.builder()
                .title(article.getTitle())
                .description(article.getDescription())
                .content(article.getContent())
                .source(article.getSource().getName())
                .url(article.getUrl())
                .imageUrl(article.getImage())
                .publishedAt(parsePublishedDate(article.getPublishedAt()))
                .build();

        newsList.add(dto);

      } catch (Exception e) {
        log.warn("Failed to convert article: {}", article.getTitle(), e);
      }
    }

    log.debug("Converted {} articles to DTOs", newsList.size());

    return newsList;
  }

  /** Парсит дату публикации из ISO 8601 формата */
  private LocalDateTime parsePublishedDate(String publishedAt) {
    if (publishedAt == null || publishedAt.isEmpty()) {
      return LocalDateTime.now();
    }

    try {
      return ZonedDateTime.parse(publishedAt, DateTimeFormatter.ISO_DATE_TIME).toLocalDateTime();
    } catch (Exception e) {
      log.warn("Failed to parse date: {}, using current time", publishedAt);
      return LocalDateTime.now();
    }
  }

  /** Строит URL с параметрами */
  private String buildUrl(
      String endpoint,
      java.util.function.Function<UriComponentsBuilder, UriComponentsBuilder> builderFunction) {
    UriComponentsBuilder builder =
        UriComponentsBuilder.fromHttpUrl(baseUrl + endpoint).queryParam("apikey", apiKey);

    builder = builderFunction.apply(builder);

    return builder.toUriString();
  }

  /** Создает HTTP entity с заголовками */
  private HttpEntity<?> createHttpEntity() {
    HttpHeaders headers = new HttpHeaders();
    headers.setAccept(List.of(MediaType.APPLICATION_JSON));
    headers.set("User-Agent", "SentimentAnalysisApp/1.0");
    return new HttpEntity<>(headers);
  }

  /** Проверяет настройку API ключа */
  private void checkApiKeyConfigured() {
    if (isApiKeyConfigured()) {
      throw new IllegalStateException(
          "GNews API key is not configured. Please set gnews.api.key property.");
    }
  }

  /** Проверяет, настроен ли API ключ */
  private boolean isApiKeyConfigured() {
    return apiKey == null || apiKey.trim().isEmpty();
  }

  /** Проверяет лимит запросов */
  private void checkRateLimit() {
    resetCounterIfNeeded();

    if (requestsToday.get() >= dailyLimit) {
      log.error("Daily API limit reached: {}/{}", requestsToday.get(), dailyLimit);
      throw new ExternalApiException("Daily API limit reached. Try again tomorrow.");
    }
  }

  /** Инкрементирует счетчик запросов */
  private void incrementRequestCounter() {
    requestsToday.incrementAndGet();
    log.debug("API requests today: {}/{}", requestsToday.get(), dailyLimit);
  }

  /** Сбрасывает счетчик если начался новый день */
  private void resetCounterIfNeeded() {
    LocalDateTime now = LocalDateTime.now();

    if (!now.toLocalDate().equals(lastResetDate.toLocalDate())) {
      log.info("Resetting daily API counter (was: {})", requestsToday.get());
      requestsToday.set(0);
      lastResetDate = now;
    }
  }

  /** Обрабатывает ошибки клиента (4xx) */
  private void handleClientError(HttpClientErrorException e, String context) {
    if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
      log.error("Unauthorized: Invalid API key for {}", context);
    } else if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
      log.error("Rate limit exceeded for {}", context);
    } else {
      log.error("Client error {} for {}: {}", e.getStatusCode(), context, e.getMessage());
    }
  }

  /** Обрабатывает ошибки сервера (5xx) */
  private void handleServerError(HttpServerErrorException e, String context) {
    log.error("Server error {} for {}: {}", e.getStatusCode(), context, e.getMessage());
  }

  // ============================================================
  // DTO КЛАССЫ ДЛЯ GNEWS API
  // ============================================================

  /** Ответ от GNews API */
  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class GNewsResponse {

    @JsonProperty("totalArticles")
    private Integer totalArticles;

    @JsonProperty("articles")
    private List<GNewsArticle> articles;
  }

  /** Статья из GNews API */
  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class GNewsArticle {

    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    @JsonProperty("content")
    private String content;

    @JsonProperty("url")
    private String url;

    @JsonProperty("image")
    private String image;

    @JsonProperty("publishedAt")
    private String publishedAt;

    @JsonProperty("source")
    private GNewsSource source;
  }

  /** Источник новости */
  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class GNewsSource {

    @JsonProperty("name")
    private String name;

    @JsonProperty("url")
    private String url;
  }
}
