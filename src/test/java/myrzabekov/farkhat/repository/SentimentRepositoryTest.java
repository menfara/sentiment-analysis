package myrzabekov.farkhat.repository;

import myrzabekov.farkhat.entity.News;
import myrzabekov.farkhat.entity.Sentiment;
import myrzabekov.farkhat.entity.SentimentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("SentimentRepository Test")
class SentimentRepositoryTest {

  @Autowired private SentimentRepository sentimentRepository;

  @Autowired private NewsRepository newsRepository;

  private News news1;
  private News news2;
  private News news3;
  private Sentiment sentiment1;
  private Sentiment sentiment2;
  private Sentiment sentiment3;

  @BeforeEach
  void setUp() {
    // Очищаем БД
    sentimentRepository.deleteAll();
    newsRepository.deleteAll();

    // Создаем новости
    news1 =
        newsRepository.save(
            News.builder()
                .title("Great news about economy")
                .content("Economy is booming...")
                .source("BBC")
                .url("https://bbc.com/economy-1")
                .publishedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build());

    news2 =
        newsRepository.save(
            News.builder()
                .title("Terrible accident happened")
                .content("Multiple casualties reported...")
                .source("CNN")
                .url("https://cnn.com/accident-1")
                .publishedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build());

    news3 =
        newsRepository.save(
            News.builder()
                .title("Weather forecast for tomorrow")
                .content("Partly cloudy...")
                .source("Weather.com")
                .url("https://weather.com/forecast-1")
                .publishedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build());

    // Создаем анализы тональности
    sentiment1 =
        Sentiment.builder()
            .sentimentType(SentimentType.POSITIVE)
            .score(0.8)
            .positiveWordsCount(15)
            .negativeWordsCount(2)
            .news(news1)
            .build();

    sentiment2 =
        Sentiment.builder()
            .sentimentType(SentimentType.NEGATIVE)
            .score(-0.7)
            .positiveWordsCount(3)
            .negativeWordsCount(18)
            .news(news2)
            .build();

    sentiment3 =
        Sentiment.builder()
            .sentimentType(SentimentType.NEUTRAL)
            .score(0.05)
            .positiveWordsCount(5)
            .negativeWordsCount(4)
            .news(news3)
            .build();

    sentimentRepository.saveAll(List.of(sentiment1, sentiment2, sentiment3));
  }

  @Test
  @DisplayName("Should find sentiment by news id")
  void shouldFindSentimentByNewsId() {
    // When
    Optional<Sentiment> found = sentimentRepository.findByNewsId(news1.getId());

    // Then
    assertThat(found).isPresent();
    assertThat(found.get().getSentimentType()).isEqualTo(SentimentType.POSITIVE);
    assertThat(found.get().getScore()).isEqualTo(0.8);
  }

  @Test
  @DisplayName("Should find all sentiments by type")
  void shouldFindAllByType() {
    // When
    List<Sentiment> positiveSentiments =
        sentimentRepository.findBySentimentType(SentimentType.POSITIVE);
    List<Sentiment> negativeSentiments =
        sentimentRepository.findBySentimentType(SentimentType.NEGATIVE);
    List<Sentiment> neutralSentiments =
        sentimentRepository.findBySentimentType(SentimentType.NEUTRAL);

    // Then
    assertThat(positiveSentiments).hasSize(1);
    assertThat(negativeSentiments).hasSize(1);
    assertThat(neutralSentiments).hasSize(1);
  }

  @Test
  @DisplayName("Should count sentiments by type")
  void shouldCountByType() {
    // When
    long positiveCount = sentimentRepository.countBySentimentType(SentimentType.POSITIVE);
    long negativeCount = sentimentRepository.countBySentimentType(SentimentType.NEGATIVE);
    long neutralCount = sentimentRepository.countBySentimentType(SentimentType.NEUTRAL);

    // Then
    assertThat(positiveCount).isEqualTo(1);
    assertThat(negativeCount).isEqualTo(1);
    assertThat(neutralCount).isEqualTo(1);
  }

  @Test
  @DisplayName("Should find sentiments analyzed between dates")
  void shouldFindByAnalyzedAtBetween() {
    // Given
    LocalDateTime start = LocalDateTime.now().minusHours(1);
    LocalDateTime end = LocalDateTime.now().plusHours(1);

    // When
    List<Sentiment> sentiments = sentimentRepository.findByAnalyzedAtBetween(start, end);

    // Then
    assertThat(sentiments).hasSize(3);
  }

  @Test
  @DisplayName("Should find sentiments with score greater than threshold")
  void shouldFindByScoreGreaterThan() {
    // When
    List<Sentiment> highScores = sentimentRepository.findByScoreGreaterThan(0.5);

    // Then
    assertThat(highScores).hasSize(1);
    assertThat(highScores.get(0).getScore()).isEqualTo(0.8);
  }

  @Test
  @DisplayName("Should find sentiments with score less than threshold")
  void shouldFindByScoreLessThan() {
    // When
    List<Sentiment> lowScores = sentimentRepository.findByScoreLessThan(-0.5);

    // Then
    assertThat(lowScores).hasSize(1);
    assertThat(lowScores.get(0).getScore()).isEqualTo(-0.7);
  }

  @Test
  @DisplayName("Should calculate average score by sentiment type")
  void shouldCalculateAverageScoreBySentimentType() {
    // When
    Double avgPositive =
        sentimentRepository.findAverageScoreBySentimentType(SentimentType.POSITIVE);
    Double avgNegative =
        sentimentRepository.findAverageScoreBySentimentType(SentimentType.NEGATIVE);

    // Then
    assertThat(avgPositive).isEqualTo(0.8);
    assertThat(avgNegative).isEqualTo(-0.7);
  }

  @Test
  @DisplayName("Should get sentiment distribution")
  void shouldGetSentimentDistribution() {
    // When
    List<Object[]> distribution = sentimentRepository.getSentimentDistribution();

    // Then
    assertThat(distribution).hasSize(3);
    // Проверяем, что результат содержит все типы
    Map<SentimentType, Long> distributionMap =
        distribution.stream()
            .collect(
                java.util.stream.Collectors.toMap(
                    arr -> (SentimentType) arr[0], arr -> (Long) arr[1]));

    assertThat(distributionMap)
        .containsEntry(SentimentType.POSITIVE, 1L)
        .containsEntry(SentimentType.NEGATIVE, 1L)
        .containsEntry(SentimentType.NEUTRAL, 1L)
        .hasSize(3);
  }

  @Test
  @DisplayName("Should check if sentiment exists for news")
  void shouldCheckIfSentimentExistsForNews() {
    // When
    boolean exists = sentimentRepository.existsByNewsId(news1.getId());
    boolean notExists = sentimentRepository.existsByNewsId(999L);

    // Then
    assertThat(exists).isTrue();
    assertThat(notExists).isFalse();
  }

  @Test
  @DisplayName("Should delete sentiment by news id")
  void shouldDeleteByNewsId() {
    // When
    long deletedCount = sentimentRepository.deleteByNewsId(news1.getId());

    // Then
    assertThat(deletedCount).isEqualTo(1);
    assertThat(sentimentRepository.count()).isEqualTo(2);
    assertThat(sentimentRepository.findByNewsId(news1.getId())).isEmpty();
  }
}
