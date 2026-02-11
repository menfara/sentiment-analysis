package myrzabekov.farkhat.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.NewsCreateDto;
import myrzabekov.farkhat.dto.NewsDto;
import myrzabekov.farkhat.entity.News;
import myrzabekov.farkhat.exception.NewsNotFoundException;
import myrzabekov.farkhat.mapper.NewsMapper;
import myrzabekov.farkhat.repository.NewsRepository;
import myrzabekov.farkhat.service.NewsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Реализация сервиса для управления новостями */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NewsServiceImpl implements NewsService {

  private final NewsRepository newsRepository;
  private final NewsMapper newsMapper;

  @Override
  public NewsDto createNews(NewsCreateDto createDto) {
    log.info("Creating new news: {}", createDto.getTitle());

    // Валидация
    validateNewsCreateDto(createDto);

    // Проверка дубликата по URL
    if (newsRepository.existsByUrl(createDto.getUrl())) {
      log.warn("News with URL already exists: {}", createDto.getUrl());
      throw new IllegalArgumentException(
          "News with this URL already exists: " + createDto.getUrl());
    }

    // Конвертируем DTO в Entity
    News news = newsMapper.toEntity(createDto);

    // Сохраняем
    News savedNews = newsRepository.save(news);

    log.info("News created successfully with ID: {}", savedNews.getId());

    return newsMapper.toDto(savedNews);
  }

  @Override
  public NewsDto saveNews(NewsCreateDto createDto) {
    log.info("Saving news: {}", createDto.getTitle());

    // Валидация
    validateNewsCreateDto(createDto);

    // Проверяем существование по URL
    return newsRepository
        .findByUrl(createDto.getUrl())
        .map(
            existingNews -> {
              log.debug("News with URL exists, updating: {}", createDto.getUrl());
              // Обновляем существующую новость
              newsMapper.updateEntityFromCreateDto(createDto, existingNews);
              News updatedNews = newsRepository.save(existingNews);
              return newsMapper.toDto(updatedNews);
            })
        .orElseGet(
            () -> {
              log.debug("News with URL doesn't exist, creating new: {}", createDto.getUrl());
              // Создаем новую
              return createNews(createDto);
            });
  }

  @Override
  @Transactional(readOnly = true)
  public NewsDto getNewsById(Long id) {
    log.debug("Fetching news by ID: {}", id);

    News news =
        newsRepository
            .findById(id)
            .orElseThrow(
                () -> {
                  log.warn("News not found with ID: {}", id);
                  return new NewsNotFoundException("News not found with id: " + id);
                });

    return newsMapper.toDto(news);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<NewsDto> getAllNews(Pageable pageable) {
    log.debug(
        "Fetching all news with pagination: page={}, size={}",
        pageable.getPageNumber(),
        pageable.getPageSize());

    Page<News> newsPage = newsRepository.findAllByOrderByPublishedAtDesc(pageable);

    log.debug(
        "Found {} news items, total pages: {}",
        newsPage.getNumberOfElements(),
        newsPage.getTotalPages());

    return newsPage.map(newsMapper::toDto);
  }

  @Override
  @Transactional(readOnly = true)
  public List<NewsDto> getAllNews() {
    log.debug("Fetching all news without pagination");

    List<News> newsList = newsRepository.findAllByOrderByPublishedAtDesc();

    log.debug("Found {} news items", newsList.size());

    return newsMapper.toDtoList(newsList);
  }

  @Override
  @Transactional(readOnly = true)
  public List<NewsDto> searchNewsByTitle(String keyword) {
    log.info("Searching news by title keyword: {}", keyword);

    if (keyword == null || keyword.trim().isEmpty()) {
      log.warn("Search keyword is empty");
      throw new IllegalArgumentException("Search keyword cannot be empty");
    }

    List<News> newsList = newsRepository.findByTitleContainingIgnoreCase(keyword.trim());

    log.info("Found {} news items matching keyword: {}", newsList.size(), keyword);

    return newsMapper.toDtoList(newsList);
  }

  @Override
  @Transactional(readOnly = true)
  public List<NewsDto> getNewsBySource(String source) {
    log.debug("Fetching news by source: {}", source);

    if (source == null || source.trim().isEmpty()) {
      throw new IllegalArgumentException("Source cannot be empty");
    }

    List<News> newsList = newsRepository.findBySource(source.trim());

    log.debug("Found {} news items from source: {}", newsList.size(), source);

    return newsMapper.toDtoList(newsList);
  }

  @Override
  @Transactional(readOnly = true)
  public List<NewsDto> getNewsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
    log.debug("Fetching news between {} and {}", startDate, endDate);

    if (startDate == null || endDate == null) {
      throw new IllegalArgumentException("Start date and end date cannot be null");
    }

    if (startDate.isAfter(endDate)) {
      throw new IllegalArgumentException("Start date must be before end date");
    }

    List<News> newsList = newsRepository.findByPublishedAtBetween(startDate, endDate);

    log.debug("Found {} news items in date range", newsList.size());

    return newsMapper.toDtoList(newsList);
  }

  @Override
  @Transactional(readOnly = true)
  public List<NewsDto> getLatestNews(int limit) {
    log.debug("Fetching latest {} news items", limit);

    if (limit <= 0) {
      throw new IllegalArgumentException("Limit must be positive");
    }

    Pageable pageable = PageRequest.of(0, limit);
    Page<News> newsPage = newsRepository.findAllByOrderByPublishedAtDesc(pageable);

    log.debug("Returning {} latest news items", newsPage.getNumberOfElements());

    return newsMapper.toDtoList(newsPage.getContent());
  }

  @Override
  @Transactional(readOnly = true)
  public List<NewsDto> getNewsWithoutSentiment() {
    log.debug("Fetching news without sentiment analysis");

    List<News> allNews = newsRepository.findAll();

    // Фильтруем новости без sentiment
    List<News> newsWithoutSentiment =
        allNews.stream().filter(news -> !news.hasSentimentAnalysis()).toList();

    log.debug("Found {} news items without sentiment analysis", newsWithoutSentiment.size());

    return newsMapper.toDtoList(newsWithoutSentiment);
  }

  @Override
  public NewsDto updateNews(Long id, NewsCreateDto updateDto) {
    log.info("Updating news with ID: {}", id);

    // Валидация
    validateNewsCreateDto(updateDto);

    // Проверяем существование
    News existingNews =
        newsRepository
            .findById(id)
            .orElseThrow(
                () -> {
                  log.warn("News not found for update with ID: {}", id);
                  return new NewsNotFoundException("News not found with id: " + id);
                });

    // Проверяем дубликат URL (если URL изменился)
    if (!existingNews.getUrl().equals(updateDto.getUrl())
        && newsRepository.existsByUrl(updateDto.getUrl())) {
      log.warn("Cannot update: News with new URL already exists: {}", updateDto.getUrl());
      throw new IllegalArgumentException(
          "News with this URL already exists: " + updateDto.getUrl());
    }

    // Обновляем поля
    newsMapper.updateEntityFromCreateDto(updateDto, existingNews);

    // Сохраняем
    News updatedNews = newsRepository.save(existingNews);

    log.info("News updated successfully with ID: {}", updatedNews.getId());

    return newsMapper.toDto(updatedNews);
  }

  @Override
  public void deleteNews(Long id) {
    log.info("Deleting news with ID: {}", id);

    if (!newsRepository.existsById(id)) {
      log.warn("Cannot delete: News not found with ID: {}", id);
      throw new NewsNotFoundException("News not found with id: " + id);
    }

    newsRepository.deleteById(id);

    log.info("News deleted successfully with ID: {}", id);
  }

  @Override
  public long deleteOldNews(LocalDateTime beforeDate) {
    log.info("Deleting news published before: {}", beforeDate);

    if (beforeDate == null) {
      throw new IllegalArgumentException("Date cannot be null");
    }

    long deletedCount = newsRepository.deleteByPublishedAtBefore(beforeDate);

    log.info("Deleted {} old news items", deletedCount);

    return deletedCount;
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existsByUrl(String url) {
    log.debug("Checking if news exists with URL: {}", url);

    if (url == null || url.trim().isEmpty()) {
      return false;
    }

    boolean exists = newsRepository.existsByUrl(url.trim());

    log.debug("News exists with URL {}: {}", url, exists);

    return exists;
  }

  @Override
  @Transactional(readOnly = true)
  public long countAllNews() {
    log.debug("Counting all news");

    long count = newsRepository.count();

    log.debug("Total news count: {}", count);

    return count;
  }

  @Override
  @Transactional(readOnly = true)
  public long countBySource(String source) {
    log.debug("Counting news by source: {}", source);

    if (source == null || source.trim().isEmpty()) {
      throw new IllegalArgumentException("Source cannot be empty");
    }

    long count = newsRepository.countBySource(source.trim());

    log.debug("News count for source {}: {}", source, count);

    return count;
  }

  /** Валидирует NewsCreateDto */
  private void validateNewsCreateDto(NewsCreateDto createDto) {
    if (createDto == null) {
      throw new IllegalArgumentException("NewsCreateDto cannot be null");
    }

    if (createDto.getTitle() == null || createDto.getTitle().trim().isEmpty()) {
      throw new IllegalArgumentException("News title cannot be empty");
    }

    if (createDto.getUrl() == null || createDto.getUrl().trim().isEmpty()) {
      throw new IllegalArgumentException("News URL cannot be empty");
    }

    if (createDto.getSource() == null || createDto.getSource().trim().isEmpty()) {
      throw new IllegalArgumentException("News source cannot be empty");
    }

    if (createDto.getPublishedAt() == null) {
      throw new IllegalArgumentException("Published date cannot be null");
    }

    // Проверка валидности URL
    if (!createDto.isValidUrl()) {
      throw new IllegalArgumentException("Invalid URL format: " + createDto.getUrl());
    }
  }
}
