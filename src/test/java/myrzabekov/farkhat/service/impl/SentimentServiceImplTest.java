package myrzabekov.farkhat.service.impl;

import myrzabekov.farkhat.dto.SentimentDto;
import myrzabekov.farkhat.entity.News;
import myrzabekov.farkhat.entity.Sentiment;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.exception.NewsNotFoundException;
import myrzabekov.farkhat.mapper.SentimentMapper;
import myrzabekov.farkhat.repository.NewsRepository;
import myrzabekov.farkhat.repository.SentimentRepository;
import myrzabekov.farkhat.util.SentimentAnalyzer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SentimentService Implementation Test")
class SentimentServiceImplTest {

  @Mock private SentimentRepository sentimentRepository;

  @Mock private NewsRepository newsRepository;

  @Mock private SentimentMapper sentimentMapper;

  @Mock private SentimentAnalyzer sentimentAnalyzer;

  @InjectMocks private SentimentServiceImpl sentimentService;

  private News testNews;
  private Sentiment testSentiment;
  private SentimentDto testSentimentDto;
  private SentimentAnalyzer.SentimentResult testAnalysisResult;

  @BeforeEach
  void setUp() {
    testNews =
        News.builder()
            .id(1L)
            .title("Great news about economy")
            .content("The economy is booming with excellent results")
            .build();

    testSentiment =
        Sentiment.builder()
            .id(1L)
            .sentimentType(SentimentType.POSITIVE)
            .score(0.8)
            .positiveWordsCount(5)
            .negativeWordsCount(1)
            .news(testNews)
            .build();

    testSentimentDto =
        SentimentDto.builder()
            .id(1L)
            .newsId(1L)
            .sentimentType(SentimentType.POSITIVE)
            .score(0.8)
            .positiveWordsCount(5)
            .negativeWordsCount(1)
            .build();

    testAnalysisResult =
        new SentimentAnalyzer.SentimentResult(0.8, SentimentType.POSITIVE, 5, 1, 10);
  }

  @Test
  @DisplayName("Should analyze news sentiment successfully")
  void shouldAnalyzeNewsSentiment() {
    // Given
    when(newsRepository.findById(1L)).thenReturn(Optional.of(testNews));
    when(sentimentRepository.existsByNewsId(1L)).thenReturn(false);
    when(sentimentAnalyzer.analyze(anyString())).thenReturn(testAnalysisResult);
    when(sentimentRepository.save(any(Sentiment.class))).thenReturn(testSentiment);
    when(sentimentMapper.toDto(testSentiment)).thenReturn(testSentimentDto);

    // When
    SentimentDto result = sentimentService.analyzeNewsSentiment(1L);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getSentimentType()).isEqualTo(SentimentType.POSITIVE);
    assertThat(result.getScore()).isEqualTo(0.8);

    verify(sentimentAnalyzer).analyze(anyString());
    verify(sentimentRepository).save(any(Sentiment.class));
  }

  @Test
  @DisplayName("Should throw exception when news not found")
  void shouldThrowExceptionWhenNewsNotFound() {
    // Given
    when(newsRepository.findById(999L)).thenReturn(Optional.empty());

    // When & Then
    assertThatThrownBy(() -> sentimentService.analyzeNewsSentiment(999L))
        .isInstanceOf(NewsNotFoundException.class)
        .hasMessageContaining("News not found");

    verify(sentimentAnalyzer, never()).analyze(anyString());
  }

  @Test
  @DisplayName("Should return existing sentiment if already analyzed")
  void shouldReturnExistingSentiment() {
    // Given
    when(newsRepository.findById(1L)).thenReturn(Optional.of(testNews));
    when(sentimentRepository.existsByNewsId(1L)).thenReturn(true);
    when(sentimentRepository.findByNewsId(1L)).thenReturn(Optional.of(testSentiment));
    when(sentimentMapper.toDto(testSentiment)).thenReturn(testSentimentDto);

    // When
    SentimentDto result = sentimentService.analyzeNewsSentiment(1L);

    // Then
    assertThat(result).isNotNull();
    verify(sentimentAnalyzer, never()).analyze(anyString());
  }

  @Test
  @DisplayName("Should get sentiment by news ID")
  void shouldGetSentimentByNewsId() {
    // Given
    when(sentimentRepository.findByNewsId(1L)).thenReturn(Optional.of(testSentiment));
    when(sentimentMapper.toDto(testSentiment)).thenReturn(testSentimentDto);

    // When
    SentimentDto result = sentimentService.getSentimentByNewsId(1L);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getNewsId()).isEqualTo(1L);
  }

  @Test
  @DisplayName("Should return null when sentiment not found")
  void shouldReturnNullWhenSentimentNotFound() {
    // Given
    when(sentimentRepository.findByNewsId(999L)).thenReturn(Optional.empty());

    // When
    SentimentDto result = sentimentService.getSentimentByNewsId(999L);

    // Then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should get sentiments by type")
  void shouldGetSentimentsByType() {
    // Given
    List<Sentiment> sentiments = List.of(testSentiment);
    when(sentimentRepository.findBySentimentType(SentimentType.POSITIVE)).thenReturn(sentiments);
    when(sentimentMapper.toDtoList(sentiments)).thenReturn(List.of(testSentimentDto));

    // When
    List<SentimentDto> result = sentimentService.getSentimentsByType(SentimentType.POSITIVE);

    // Then
    assertThat(result).hasSize(1);
    assertThat(result.get(0).getSentimentType()).isEqualTo(SentimentType.POSITIVE);
  }

  @Test
  @DisplayName("Should count sentiments by type")
  void shouldCountByType() {
    // Given
    when(sentimentRepository.countBySentimentType(SentimentType.POSITIVE)).thenReturn(5L);

    // When
    long count = sentimentService.countByType(SentimentType.POSITIVE);

    // Then
    assertThat(count).isEqualTo(5L);
  }

  @Test
  @DisplayName("Should get average score by type")
  void shouldGetAverageScoreByType() {
    // Given
    when(sentimentRepository.findAverageScoreBySentimentType(SentimentType.POSITIVE))
        .thenReturn(0.75);

    // When
    Double avgScore = sentimentService.getAverageScoreByType(SentimentType.POSITIVE);

    // Then
    assertThat(avgScore).isEqualTo(0.75);
  }

  @Test
  @DisplayName("Should get sentiment distribution")
  void shouldGetSentimentDistribution() {
    // Given
    List<Object[]> rawDistribution =
        List.of(
            new Object[] {SentimentType.POSITIVE, 10L}, new Object[] {SentimentType.NEGATIVE, 5L});
    when(sentimentRepository.getSentimentDistribution()).thenReturn(rawDistribution);

    // When
    Map<SentimentType, Long> distribution = sentimentService.getSentimentDistribution();

    // Then
    assertThat(distribution).hasSize(3); // All types present
    assertThat(distribution.get(SentimentType.POSITIVE)).isEqualTo(10L);
    assertThat(distribution.get(SentimentType.NEGATIVE)).isEqualTo(5L);
    assertThat(distribution.get(SentimentType.NEUTRAL)).isEqualTo(0L);
  }

  @Test
  @DisplayName("Should reanalyze news")
  void shouldReanalyzeNews() {
    // Given
    when(sentimentRepository.existsByNewsId(1L)).thenReturn(true);
    when(sentimentRepository.deleteByNewsId(1L)).thenReturn(1);
    when(newsRepository.findById(1L)).thenReturn(Optional.of(testNews));
    when(sentimentAnalyzer.analyze(anyString())).thenReturn(testAnalysisResult);
    when(sentimentRepository.save(any(Sentiment.class))).thenReturn(testSentiment);
    when(sentimentMapper.toDto(testSentiment)).thenReturn(testSentimentDto);

    // When
    SentimentDto result = sentimentService.reanalyzeNews(1L);

    // Then
    assertThat(result).isNotNull();
    verify(sentimentRepository).deleteByNewsId(1L);
    verify(sentimentAnalyzer).analyze(anyString());
  }

  @Test
  @DisplayName("Should delete sentiment by news ID")
  void shouldDeleteSentimentByNewsId() {
    // Given
    when(sentimentRepository.existsByNewsId(1L)).thenReturn(true);
    when(sentimentRepository.deleteByNewsId(1L)).thenReturn(1);

    // When
    sentimentService.deleteSentimentByNewsId(1L);

    // Then
    verify(sentimentRepository).deleteByNewsId(1L);
  }

  @Test
  @DisplayName("Should check if sentiment exists")
  void shouldCheckIfSentimentExists() {
    // Given
    when(sentimentRepository.existsByNewsId(1L)).thenReturn(true);

    // When
    boolean exists = sentimentService.existsByNewsId(1L);

    // Then
    assertThat(exists).isTrue();
  }
}
