package myrzabekov.farkhat.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.SentimentDto;
import myrzabekov.farkhat.entity.News;
import myrzabekov.farkhat.entity.Sentiment;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.exception.NewsNotFoundException;
import myrzabekov.farkhat.mapper.SentimentMapper;
import myrzabekov.farkhat.repository.NewsRepository;
import myrzabekov.farkhat.repository.SentimentRepository;
import myrzabekov.farkhat.service.SentimentService;
import myrzabekov.farkhat.util.SentimentAnalyzer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Реализация сервиса для работы с анализом тональности */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SentimentServiceImpl implements SentimentService {

  private final SentimentRepository sentimentRepository;
  private final NewsRepository newsRepository;
  private final SentimentMapper sentimentMapper;
  private final SentimentAnalyzer sentimentAnalyzer;

  @Override
  public SentimentDto analyzeNewsSentiment(Long newsId) {
    log.info("Starting sentiment analysis for news ID: {}", newsId);

    // Проверяем существование новости
    News news =
        newsRepository
            .findById(newsId)
            .orElseThrow(() -> new NewsNotFoundException("News not found with id: " + newsId));

    // Проверяем, не был ли уже проведен анализ
    if (sentimentRepository.existsByNewsId(newsId)) {
      log.warn(
          "Sentiment analysis already exists for news ID: {}. Use reanalyzeNews() to override.",
          newsId);
      return getSentimentByNewsId(newsId);
    }

    // Получаем полный текст новости
    String fullText = news.getFullText();

    if (fullText == null || fullText.trim().isEmpty()) {
      log.warn("News ID: {} has no content to analyze", newsId);
      throw new IllegalArgumentException("News has no content for sentiment analysis");
    }

    // Анализируем тональность
    log.debug("Analyzing text of length: {} characters", fullText.length());
    SentimentAnalyzer.SentimentResult result = sentimentAnalyzer.analyze(fullText);

    // Создаем сущность Sentiment
    Sentiment sentiment =
        Sentiment.builder()
            .sentimentType(result.type())
            .score(result.score())
            .positiveWordsCount(result.positiveCount())
            .negativeWordsCount(result.negativeCount())
            .news(news)
            .build();

    // Сохраняем
    Sentiment savedSentiment = sentimentRepository.save(sentiment);

    log.info(
        "Sentiment analysis completed for news ID: {}. Type: {}, Score: {}",
        newsId,
        result.type(),
        result.score());

    return sentimentMapper.toDto(savedSentiment);
  }

  @Override
  @Transactional(readOnly = true)
  public SentimentDto getSentimentByNewsId(Long newsId) {
    log.debug("Fetching sentiment for news ID: {}", newsId);

    return sentimentRepository
        .findByNewsId(newsId)
        .map(
            sentiment -> {
              log.debug("Found sentiment for news ID: {}", newsId);
              return sentimentMapper.toDto(sentiment);
            })
        .orElse(null);
  }

  @Override
  public SentimentDto saveSentiment(SentimentDto sentimentDto) {
    log.info("Saving sentiment: {}", sentimentDto);

    // Валидация
    if (sentimentDto.getNewsId() == null) {
      throw new IllegalArgumentException("News ID cannot be null");
    }

    // Проверяем существование новости
    News news =
        newsRepository
            .findById(sentimentDto.getNewsId())
            .orElseThrow(
                () ->
                    new NewsNotFoundException(
                        "News not found with id: " + sentimentDto.getNewsId()));

    // Конвертируем DTO в Entity
    Sentiment sentiment = sentimentMapper.toEntity(sentimentDto);
    sentiment.setNews(news);

    // Сохраняем
    Sentiment savedSentiment = sentimentRepository.save(sentiment);

    log.info("Sentiment saved successfully with ID: {}", savedSentiment.getId());

    return sentimentMapper.toDto(savedSentiment);
  }

  @Override
  @Transactional(readOnly = true)
  public List<SentimentDto> getSentimentsByType(SentimentType type) {
    log.debug("Fetching sentiments by type: {}", type);

    List<Sentiment> sentiments = sentimentRepository.findBySentimentType(type);

    log.debug("Found {} sentiments of type: {}", sentiments.size(), type);

    return sentimentMapper.toDtoList(sentiments);
  }

  @Override
  @Transactional(readOnly = true)
  public List<SentimentDto> getSentimentsByDateRange(
      LocalDateTime startDate, LocalDateTime endDate) {
    log.debug("Fetching sentiments between {} and {}", startDate, endDate);

    if (startDate.isAfter(endDate)) {
      throw new IllegalArgumentException("Start date must be before end date");
    }

    List<Sentiment> sentiments = sentimentRepository.findByAnalyzedAtBetween(startDate, endDate);

    log.debug("Found {} sentiments in date range", sentiments.size());

    return sentimentMapper.toDtoList(sentiments);
  }

  @Override
  @Transactional(readOnly = true)
  public List<SentimentDto> getStrongSentiments(double threshold) {
    log.debug("Fetching strong sentiments with threshold: {}", threshold);

    if (threshold < 0 || threshold > 1) {
      throw new IllegalArgumentException("Threshold must be between 0 and 1");
    }

    // Получаем позитивные с score > threshold
    List<Sentiment> positiveSentiments = sentimentRepository.findByScoreGreaterThan(threshold);

    // Получаем негативные с score < -threshold
    List<Sentiment> negativeSentiments = sentimentRepository.findByScoreLessThan(-threshold);

    // Объединяем результаты
    List<Sentiment> allStrongSentiments = new java.util.ArrayList<>(positiveSentiments);
    allStrongSentiments.addAll(negativeSentiments);

    log.debug(
        "Found {} strong sentiments (positive: {}, negative: {})",
        allStrongSentiments.size(),
        positiveSentiments.size(),
        negativeSentiments.size());

    return sentimentMapper.toDtoList(allStrongSentiments);
  }

  @Override
  @Transactional(readOnly = true)
  public long countByType(SentimentType type) {
    log.debug("Counting sentiments by type: {}", type);

    long count = sentimentRepository.countBySentimentType(type);

    log.debug("Count of {} sentiments: {}", type, count);

    return count;
  }

  @Override
  @Transactional(readOnly = true)
  public Double getAverageScoreByType(SentimentType type) {
    log.debug("Calculating average score for type: {}", type);

    Double avgScore = sentimentRepository.findAverageScoreBySentimentType(type);

    log.debug("Average score for {}: {}", type, avgScore);

    return avgScore != null ? avgScore : 0.0;
  }

  @Override
  @Transactional(readOnly = true)
  public Map<SentimentType, Long> getSentimentDistribution() {
    log.debug("Fetching sentiment distribution");

    List<Object[]> distribution = sentimentRepository.getSentimentDistribution();

    Map<SentimentType, Long> distributionMap =
        distribution.stream()
            .collect(Collectors.toMap(arr -> (SentimentType) arr[0], arr -> (Long) arr[1]));

    // Добавляем отсутствующие типы с нулевым значением
    for (SentimentType type : SentimentType.values()) {
      distributionMap.putIfAbsent(type, 0L);
    }

    log.debug("Sentiment distribution: {}", distributionMap);

    return distributionMap;
  }

  @Override
  public SentimentDto reanalyzeNews(Long newsId) {
    log.info("Reanalyzing sentiment for news ID: {}", newsId);

    // Удаляем существующий анализ (если есть)
    if (sentimentRepository.existsByNewsId(newsId)) {
      log.debug("Deleting existing sentiment for news ID: {}", newsId);
      sentimentRepository.deleteByNewsId(newsId);
    }

    // Запускаем новый анализ
    return analyzeNewsSentiment(newsId);
  }

  @Override
  public void deleteSentimentByNewsId(Long newsId) {
    log.info("Deleting sentiment for news ID: {}", newsId);

    if (!sentimentRepository.existsByNewsId(newsId)) {
      log.warn("No sentiment found for news ID: {}", newsId);
      return;
    }

    long deletedCount = sentimentRepository.deleteByNewsId(newsId);

    log.info("Deleted {} sentiment record(s) for news ID: {}", deletedCount, newsId);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existsByNewsId(Long newsId) {
    log.debug("Checking if sentiment exists for news ID: {}", newsId);

    boolean exists = sentimentRepository.existsByNewsId(newsId);

    log.debug("Sentiment exists for news ID {}: {}", newsId, exists);

    return exists;
  }
}
