package myrzabekov.farkhat.service;

import myrzabekov.farkhat.dto.NewsCreateDto;

import java.util.List;

/** Сервис для интеграции с внешними News API */
public interface NewsApiService {

  /**
   * Получает последние новости из внешнего API
   *
   * @return список новостей
   */
  List<NewsCreateDto> fetchLatestNews();

  /**
   * Получает новости по категории
   *
   * @param category категория (например, "technology", "business", "sports")
   * @return список новостей
   */
  List<NewsCreateDto> fetchNewsByCategory(String category);

  /**
   * Получает новости по ключевому слову
   *
   * @param keyword ключевое слово для поиска
   * @return список новостей
   */
  List<NewsCreateDto> fetchNewsByKeyword(String keyword);

  /**
   * Получает новости из конкретного источника
   *
   * @param source название источника
   * @return список новостей
   */
  List<NewsCreateDto> fetchNewsBySource(String source);

  /**
   * Получает топ новости (headline news)
   *
   * @param country код страны (например, "us", "kz")
   * @return список топ новостей
   */
  List<NewsCreateDto> fetchTopHeadlines(String country);

  /**
   * Получает новости по нескольким параметрам
   *
   * @param keyword ключевое слово (опционально)
   * @param category категория (опционально)
   * @param source источник (опционально)
   * @param limit максимальное количество новостей
   * @return список новостей
   */
  List<NewsCreateDto> fetchNews(String keyword, String category, String source, int limit);

  /**
   * Проверяет доступность API
   *
   * @return true если API доступен
   */
  boolean isApiAvailable();

  /**
   * Получает информацию о текущем API провайдере
   *
   * @return название и версия API
   */
  String getApiInfo();

  /**
   * Получает статистику использования API (для мониторинга лимитов)
   *
   * @return информация о лимитах и использовании
   */
  ApiUsageStats getUsageStats();

  /** Класс для статистики использования API */
  class ApiUsageStats {
    private final int requestsToday;
    private final int dailyLimit;
    private final int remainingRequests;

    public ApiUsageStats(int requestsToday, int dailyLimit, int remainingRequests) {
      this.requestsToday = requestsToday;
      this.dailyLimit = dailyLimit;
      this.remainingRequests = remainingRequests;
    }

    public int getRequestsToday() {
      return requestsToday;
    }

    public int getDailyLimit() {
      return dailyLimit;
    }

    public int getRemainingRequests() {
      return remainingRequests;
    }

    @Override
    public String toString() {
      return String.format(
          "ApiUsageStats{today=%d, limit=%d, remaining=%d}",
          requestsToday, dailyLimit, remainingRequests);
    }
  }
}
