package myrzabekov.farkhat.service.impl;

import myrzabekov.farkhat.dto.StatisticsDto;
import myrzabekov.farkhat.entity.News;
import myrzabekov.farkhat.entity.Sentiment;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.repository.NewsRepository;
import myrzabekov.farkhat.repository.SentimentRepository;
import myrzabekov.farkhat.service.StatisticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatisticsService Implementation Test")
class StatisticsServiceImplTest {

  @Mock private NewsRepository newsRepository;

  @Mock private SentimentRepository sentimentRepository;

  @InjectMocks private StatisticsServiceImpl statisticsService;

  private News testNews1;
  private News testNews2;
  private Sentiment positiveSentiment;
  private Sentiment negativeSentiment;

  @BeforeEach
  void setUp() {
    testNews1 =
        News.builder()
            .id(1L)
            .title("Good news")
            .source("BBC")
            .publishedAt(LocalDateTime.now())
            .build();

    testNews2 =
        News.builder()
            .id(2L)
            .title("Bad news")
            .source("CNN")
            .publishedAt(LocalDateTime.now())
            .build();

    positiveSentiment =
        Sentiment.builder()
            .id(1L)
            .sentimentType(SentimentType.POSITIVE)
            .score(0.8)
            .news(testNews1)
            .analyzedAt(LocalDateTime.now())
            .build();

    negativeSentiment =
        Sentiment.builder()
            .id(2L)
            .sentimentType(SentimentType.NEGATIVE)
            .score(-0.6)
            .news(testNews2)
            .analyzedAt(LocalDateTime.now())
            .build();

    testNews1.setSentiment(positiveSentiment);
    testNews2.setSentiment(negativeSentiment);
  }

  @Test
  @DisplayName("Should generate daily statistics")
  void shouldGenerateDailyStatistics() {
    // Given
    List<News> newsList = List.of(testNews1, testNews2);

      when(newsRepository.findByPublishedAtBetween(any(), any())).thenReturn(newsList);
    when(sentimentRepository.findByAnalyzedAtBetween(any(), any()))
        .thenReturn(List.of(positiveSentiment, negativeSentiment));

    // When
    StatisticsDto stats = statisticsService.getDailyStatistics();

    // Then
    assertThat(stats).isNotNull();
    assertThat(stats.getPeriod()).isEqualTo("daily");
    assertThat(stats.getTotalNews()).isEqualTo(2);
    verify(newsRepository).findByPublishedAtBetween(any(), any());
  }

  @Test
  @DisplayName("Should generate weekly statistics")
  void shouldGenerateWeeklyStatistics() {
    // Given
    List<News> newsList = List.of(testNews1);
    when(newsRepository.findByPublishedAtBetween(any(), any())).thenReturn(newsList);
    when(sentimentRepository.findByAnalyzedAtBetween(any(), any()))
        .thenReturn(List.of(positiveSentiment));

    // When
    StatisticsDto stats = statisticsService.getWeeklyStatistics();

    // Then
    assertThat(stats).isNotNull();
    assertThat(stats.getPeriod()).isEqualTo("weekly");
    assertThat(stats.getTotalNews()).isEqualTo(1);
  }

  @Test
  @DisplayName("Should calculate sentiment distribution percentage")
  void shouldCalculateSentimentDistributionPercentage() {
    // Given
    List<Object[]> distribution =
        List.of(
            new Object[] {SentimentType.POSITIVE, 3L}, new Object[] {SentimentType.NEGATIVE, 1L});
    when(sentimentRepository.getSentimentDistribution()).thenReturn(distribution);

    // When
    Map<SentimentType, Double> percentages = statisticsService.getSentimentDistributionPercentage();

    // Then
    assertThat(percentages).isNotNull();
    assertThat(percentages.get(SentimentType.POSITIVE)).isEqualTo(75.0);
    assertThat(percentages.get(SentimentType.NEGATIVE)).isEqualTo(25.0);
    assertThat(percentages.get(SentimentType.NEUTRAL)).isEqualTo(0.0);
  }

  @Test
  @DisplayName("Should get source distribution")
  void shouldGetSourceDistribution() {
    // Given
    List<News> newsList = List.of(testNews1, testNews2);
    when(newsRepository.findAll()).thenReturn(newsList);

    // When
    Map<String, Integer> distribution = statisticsService.getSourceDistribution();

    // Then
    assertThat(distribution).isNotNull();
    assertThat(distribution).containsKeys("BBC", "CNN");
    assertThat(distribution.get("BBC")).isEqualTo(1);
    assertThat(distribution.get("CNN")).isEqualTo(1);
  }

  @Test
  @DisplayName("Should get source distribution for date range")
  void shouldGetSourceDistributionForDateRange() {
    // Given
    LocalDateTime start = LocalDateTime.now().minusDays(7);
    LocalDateTime end = LocalDateTime.now();
    List<News> newsList = List.of(testNews1, testNews2);

    when(newsRepository.findByPublishedAtBetween(start, end)).thenReturn(newsList);

    // When
    Map<String, Integer> distribution = statisticsService.getSourceDistribution(start, end);

    // Then
    assertThat(distribution).isNotNull();
    assertThat(distribution).hasSize(2);
  }

  @Test
  @DisplayName("Should get top N sources")
  void shouldGetTopSources() {
    // Given
    News news3 = News.builder().id(3L).source("BBC").build();
    News news4 = News.builder().id(4L).source("BBC").build();
    List<News> newsList = List.of(testNews1, testNews2, news3, news4);

    when(newsRepository.findAll()).thenReturn(newsList);

    // When
    Map<String, Integer> topSources = statisticsService.getTopSources(2);

    // Then
    assertThat(topSources).isNotNull();
    assertThat(topSources).hasSize(2);
    // BBC должен быть первым (3 новости)
    assertThat(new ArrayList<>(topSources.keySet()).get(0)).isEqualTo("BBC");
  }

  @Test
  @DisplayName("Should calculate average sentiment")
  void shouldCalculateAverageSentiment() {
    // Given
    LocalDateTime start = LocalDateTime.now().minusDays(1);
    LocalDateTime end = LocalDateTime.now();
    List<Sentiment> sentiments = List.of(positiveSentiment, negativeSentiment);

    when(sentimentRepository.findByAnalyzedAtBetween(start, end)).thenReturn(sentiments);

    // When
    Double avgSentiment = statisticsService.getAverageSentiment(start, end);

    // Then
    assertThat(avgSentiment).isNotNull();
    assertThat(avgSentiment).isEqualTo(0.1); // (0.8 + (-0.6)) / 2
  }

  @Test
  @DisplayName("Should get sentiment trend")
  void shouldGetSentimentTrend() {
    // Given
    when(sentimentRepository.findByAnalyzedAtBetween(any(), any()))
        .thenReturn(List.of(positiveSentiment));

    // When
    Map<LocalDateTime, Double> trend = statisticsService.getSentimentTrend(7);

    // Then
    assertThat(trend).isNotNull();
    assertThat(trend).hasSize(7);
  }

  @Test
  @DisplayName("Should get news count trend")
  void shouldGetNewsCountTrend() {
    // Given
    when(newsRepository.findByPublishedAtBetween(any(), any())).thenReturn(List.of(testNews1));

    // When
    Map<LocalDateTime, Integer> trend = statisticsService.getNewsCountTrend(7);

    // Then
    assertThat(trend).isNotNull();
    assertThat(trend).hasSize(7);
  }

  @Test
  @DisplayName("Should get most positive news")
  void shouldGetMostPositiveNews() {
    // Given
    LocalDateTime start = LocalDateTime.now().minusDays(7);
    LocalDateTime end = LocalDateTime.now();

    when(sentimentRepository.findByAnalyzedAtBetween(start, end))
        .thenReturn(List.of(positiveSentiment));

    // When
    List<Long> newsIds = statisticsService.getMostPositiveNews(start, end, 5);

    // Then
    assertThat(newsIds).isNotNull();
    assertThat(newsIds).containsExactly(1L);
  }

  @Test
  @DisplayName("Should get most negative news")
  void shouldGetMostNegativeNews() {
    // Given
    LocalDateTime start = LocalDateTime.now().minusDays(7);
    LocalDateTime end = LocalDateTime.now();

    when(sentimentRepository.findByAnalyzedAtBetween(start, end))
        .thenReturn(List.of(negativeSentiment));

    // When
    List<Long> newsIds = statisticsService.getMostNegativeNews(start, end, 5);

    // Then
    assertThat(newsIds).isNotNull();
    assertThat(newsIds).containsExactly(2L);
  }

  @Test
  @DisplayName("Should calculate analysis coverage percentage")
  void shouldCalculateAnalysisCoveragePercentage() {
    // Given
    when(newsRepository.count()).thenReturn(10L);
    when(sentimentRepository.count()).thenReturn(7L);

    // When
    Double coverage = statisticsService.getAnalysisCoveragePercentage();

    // Then
    assertThat(coverage).isNotNull();
    assertThat(coverage).isEqualTo(70.0);
  }

  @Test
  @DisplayName("Should get system statistics")
  void shouldGetSystemStatistics() {
    // Given
    when(newsRepository.count()).thenReturn(10L);
    when(sentimentRepository.count()).thenReturn(7L);
    when(sentimentRepository.findAll()).thenReturn(List.of(positiveSentiment, negativeSentiment));
    when(sentimentRepository.countBySentimentType(any())).thenReturn(1L);
    when(newsRepository.findAllByOrderByPublishedAtDesc())
        .thenReturn(List.of(testNews1, testNews2));

    // When
    StatisticsService.SystemStats stats = statisticsService.getSystemStatistics();

    // Then
    assertThat(stats).isNotNull();
    assertThat(stats.totalNews()).isEqualTo(10L);
    assertThat(stats.analyzedNews()).isEqualTo(7L);
    assertThat(stats.unanalyzedNews()).isEqualTo(3L);
  }
}
