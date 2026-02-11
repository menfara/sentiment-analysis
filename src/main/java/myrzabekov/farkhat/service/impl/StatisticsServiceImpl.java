package myrzabekov.farkhat.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.dto.StatisticsDto;
import myrzabekov.farkhat.entity.News;
import myrzabekov.farkhat.entity.Sentiment;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.repository.NewsRepository;
import myrzabekov.farkhat.repository.SentimentRepository;
import myrzabekov.farkhat.service.StatisticsService;
import myrzabekov.farkhat.util.DateTimeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Реализация сервиса для генерации статистики и аналитики
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private final NewsRepository newsRepository;
    private final SentimentRepository sentimentRepository;

    @Override
    public StatisticsDto getDailyStatistics() {
        log.debug("Generating daily statistics");

        LocalDateTime startOfDay = DateTimeUtil.getStartOfToday();
        LocalDateTime endOfDay = DateTimeUtil.getEndOfToday();

        return getStatistics(startOfDay, endOfDay, "daily");
    }

    @Override
    public StatisticsDto getWeeklyStatistics() {
        log.debug("Generating weekly statistics");

        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(7);

        return getStatistics(startDate, endDate, "weekly");
    }

    @Override
    public StatisticsDto getMonthlyStatistics() {
        log.debug("Generating monthly statistics");

        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);

        return getStatistics(startDate, endDate, "monthly");
    }

    @Override
    public StatisticsDto getStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        return getStatistics(startDate, endDate, "custom");
    }

    /**
     * Внутренний метод для генерации статистики за период
     */
    private StatisticsDto getStatistics(LocalDateTime startDate, LocalDateTime endDate, String period) {
        log.info("Generating {} statistics from {} to {}", period, startDate, endDate);

        // Получаем все новости за период
        List<News> allNews = newsRepository.findByPublishedAtBetween(startDate, endDate);
        int totalNews = allNews.size();

        // Фильтруем новости с анализом
        List<News> analyzedNews = allNews.stream()
                .filter(News::hasSentimentAnalysis)
                .toList();
        int analyzedCount = analyzedNews.size();

        // Подсчитываем по типам
        Map<SentimentType, Long> distribution = getSentimentDistributionForPeriod(startDate, endDate);

        int positiveCount = distribution.getOrDefault(SentimentType.POSITIVE, 0L).intValue();
        int negativeCount = distribution.getOrDefault(SentimentType.NEGATIVE, 0L).intValue();
        int neutralCount = distribution.getOrDefault(SentimentType.NEUTRAL, 0L).intValue();

        // Вычисляем средний score
        Double avgScore = getAverageSentiment(startDate, endDate);

        // Распределение по источникам
        Map<String, Integer> sourcesDistribution = getSourceDistribution(startDate, endDate);

        StatisticsDto stats = StatisticsDto.builder()
                .period(period)
                .startDate(startDate)
                .endDate(endDate)
                .totalNews(totalNews)
                .analyzedNews(analyzedCount)
                .positiveCount(positiveCount)
                .negativeCount(negativeCount)
                .neutralCount(neutralCount)
                .averageScore(avgScore)
                .sourcesDistribution(sourcesDistribution)
                .build();

        log.info("Statistics generated: total={}, analyzed={}, avgScore={}",
                totalNews, analyzedCount, avgScore);

        return stats;
    }

    @Override
    public Map<SentimentType, Double> getSentimentDistributionPercentage() {
        log.debug("Calculating sentiment distribution percentages");

        Map<SentimentType, Long> distribution = sentimentRepository.getSentimentDistribution()
                .stream()
                .collect(Collectors.toMap(
                        arr -> (SentimentType) arr[0],
                        arr -> (Long) arr[1]
                ));

        long total = distribution.values().stream().mapToLong(Long::longValue).sum();

        if (total == 0) {
            log.warn("No sentiment data available for percentage calculation");
            return Map.of(
                    SentimentType.POSITIVE, 0.0,
                    SentimentType.NEGATIVE, 0.0,
                    SentimentType.NEUTRAL, 0.0
            );
        }

        Map<SentimentType, Double> percentages = new HashMap<>();
        for (SentimentType type : SentimentType.values()) {
            long count = distribution.getOrDefault(type, 0L);
            double percentage = (count * 100.0) / total;
            percentages.put(type, percentage);
        }

        log.debug("Distribution percentages: {}", percentages);

        return percentages;
    }

    @Override
    public Map<String, Integer> getSourceDistribution() {
        log.debug("Calculating source distribution");

        List<News> allNews = newsRepository.findAll();

        Map<String, Integer> distribution = allNews.stream()
                .collect(Collectors.groupingBy(
                        News::getSource,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        log.debug("Found {} unique sources", distribution.size());

        return distribution;
    }

    @Override
    public Map<String, Integer> getSourceDistribution(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Calculating source distribution from {} to {}", startDate, endDate);

        List<News> newsInRange = newsRepository.findByPublishedAtBetween(startDate, endDate);

        Map<String, Integer> distribution = newsInRange.stream()
                .collect(Collectors.groupingBy(
                        News::getSource,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        log.debug("Found {} unique sources in date range", distribution.size());

        return distribution;
    }

    @Override
    public Map<String, Integer> getTopSources(int limit) {
        log.debug("Calculating top {} sources", limit);

        Map<String, Integer> allSources = getSourceDistribution();

        Map<String, Integer> topSources = allSources.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));

        log.debug("Top {} sources: {}", limit, topSources.keySet());

        return topSources;
    }

    @Override
    public Double getAverageSentiment(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Calculating average sentiment from {} to {}", startDate, endDate);

        List<Sentiment> sentiments = sentimentRepository.findByAnalyzedAtBetween(startDate, endDate);

        if (sentiments.isEmpty()) {
            log.warn("No sentiments found for average calculation");
            return 0.0;
        }

        double avgScore = sentiments.stream()
                .mapToDouble(Sentiment::getScore)
                .average()
                .orElse(0.0);

        log.debug("Average sentiment score: {}", avgScore);

        return avgScore;
    }

    @Override
    public Map<LocalDateTime, Double> getSentimentTrend(int days) {
        log.debug("Calculating sentiment trend for {} days", days);

        Map<LocalDateTime, Double> trend = new LinkedHashMap<>();
        LocalDateTime endDate = LocalDateTime.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime dayStart = DateTimeUtil.getStartOfDay(endDate.minusDays(i));
            LocalDateTime dayEnd = DateTimeUtil.getEndOfDay(endDate.minusDays(i));

            Double avgSentiment = getAverageSentiment(dayStart, dayEnd);
            trend.put(dayStart, avgSentiment);
        }

        log.debug("Sentiment trend calculated for {} days", days);

        return trend;
    }

    @Override
    public Map<LocalDateTime, Integer> getNewsCountTrend(int days) {
        log.debug("Calculating news count trend for {} days", days);

        Map<LocalDateTime, Integer> trend = new LinkedHashMap<>();
        LocalDateTime endDate = LocalDateTime.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime dayStart = DateTimeUtil.getStartOfDay(endDate.minusDays(i));
            LocalDateTime dayEnd = DateTimeUtil.getEndOfDay(endDate.minusDays(i));

            List<News> newsForDay = newsRepository.findByPublishedAtBetween(dayStart, dayEnd);
            trend.put(dayStart, newsForDay.size());
        }

        log.debug("News count trend calculated for {} days", days);

        return trend;
    }

    @Override
    public List<Long> getMostPositiveNews(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        log.debug("Finding top {} positive news from {} to {}", limit, startDate, endDate);

        List<Sentiment> sentiments = sentimentRepository.findByAnalyzedAtBetween(startDate, endDate);

        List<Long> newsIds = sentiments.stream()
                .filter(s -> s.getSentimentType() == SentimentType.POSITIVE)
                .sorted(Comparator.comparing(Sentiment::getScore).reversed())
                .limit(limit)
                .map(s -> s.getNews().getId())
                .toList();

        log.debug("Found {} most positive news", newsIds.size());

        return newsIds;
    }

    @Override
    public List<Long> getMostNegativeNews(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        log.debug("Finding top {} negative news from {} to {}", limit, startDate, endDate);

        List<Sentiment> sentiments = sentimentRepository.findByAnalyzedAtBetween(startDate, endDate);

        List<Long> newsIds = sentiments.stream()
                .filter(s -> s.getSentimentType() == SentimentType.NEGATIVE)
                .sorted(Comparator.comparing(Sentiment::getScore))
                .limit(limit)
                .map(s -> s.getNews().getId())
                .toList();

        log.debug("Found {} most negative news", newsIds.size());

        return newsIds;
    }

    @Override
    public Double getAnalysisCoveragePercentage() {
        log.debug("Calculating analysis coverage percentage");

        long totalNews = newsRepository.count();

        if (totalNews == 0) {
            log.warn("No news in database for coverage calculation");
            return 0.0;
        }

        long analyzedNews = sentimentRepository.count();
        double percentage = (analyzedNews * 100.0) / totalNews;

        log.debug("Analysis coverage: {}% ({}/{})", percentage, analyzedNews, totalNews);

        return percentage;
    }

    @Override
    public SystemStats getSystemStatistics() {
        log.info("Generating system statistics");

        long totalNews = newsRepository.count();
        long analyzedNews = sentimentRepository.count();
        long unanalyzedNews = totalNews - analyzedNews;

        // Средняя тональность всех анализов
        List<Sentiment> allSentiments = sentimentRepository.findAll();
        Double averageSentiment = allSentiments.isEmpty() ? 0.0 :
                allSentiments.stream()
                        .mapToDouble(Sentiment::getScore)
                        .average()
                        .orElse(0.0);

        // Распределение по типам
        Map<SentimentType, Long> distribution = new HashMap<>();
        for (SentimentType type : SentimentType.values()) {
            long count = sentimentRepository.countBySentimentType(type);
            distribution.put(type, count);
        }

        // Даты первой и последней новости
        List<News> allNews = newsRepository.findAllByOrderByPublishedAtDesc();
        LocalDateTime oldestNewsDate = allNews.isEmpty() ? null :
                allNews.get(allNews.size() - 1).getPublishedAt();
        LocalDateTime newestNewsDate = allNews.isEmpty() ? null :
                allNews.get(0).getPublishedAt();

        SystemStats stats = new SystemStats(
                totalNews,
                analyzedNews,
                unanalyzedNews,
                averageSentiment,
                distribution,
                oldestNewsDate,
                newestNewsDate
        );

        log.info("System statistics: {}", stats);

        return stats;
    }

    /**
     * Вспомогательный метод для получения распределения за период
     */
    private Map<SentimentType, Long> getSentimentDistributionForPeriod(
            LocalDateTime startDate, LocalDateTime endDate) {

        List<Sentiment> sentiments = sentimentRepository.findByAnalyzedAtBetween(startDate, endDate);

        Map<SentimentType, Long> distribution = sentiments.stream()
                .collect(Collectors.groupingBy(
                        Sentiment::getSentimentType,
                        Collectors.counting()
                ));

        // Заполняем отсутствующие типы нулями
        for (SentimentType type : SentimentType.values()) {
            distribution.putIfAbsent(type, 0L);
        }

        return distribution;
    }
}