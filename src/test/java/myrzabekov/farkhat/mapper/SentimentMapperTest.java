package myrzabekov.farkhat.mapper;

import myrzabekov.farkhat.dto.SentimentDto;
import myrzabekov.farkhat.entity.News;
import myrzabekov.farkhat.entity.Sentiment;
import myrzabekov.farkhat.entity.SentimentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("SentimentMapper Test")
class SentimentMapperTest {

  @Autowired private SentimentMapper sentimentMapper;

  @Test
  @DisplayName("Should map Sentiment entity to DTO")
  void shouldMapEntityToDto() {
    // Given
    News news = News.builder().id(1L).title("Test News").build();

    Sentiment sentiment =
        Sentiment.builder()
            .id(1L)
            .sentimentType(SentimentType.POSITIVE)
            .score(0.8)
            .positiveWordsCount(15)
            .negativeWordsCount(2)
            .analyzedAt(LocalDateTime.now())
            .news(news)
            .build();

    // When
    SentimentDto dto = sentimentMapper.toDto(sentiment);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getId()).isEqualTo(1L);
    assertThat(dto.getNewsId()).isEqualTo(1L);
    assertThat(dto.getSentimentType()).isEqualTo(SentimentType.POSITIVE);
    assertThat(dto.getScore()).isEqualTo(0.8);
    assertThat(dto.getPositiveWordsCount()).isEqualTo(15);
    assertThat(dto.getNegativeWordsCount()).isEqualTo(2);
    assertThat(dto.getAnalyzedAt()).isNotNull();
  }

  @Test
  @DisplayName("Should map DTO to Sentiment entity")
  void shouldMapDtoToEntity() {
    // Given
    SentimentDto dto =
        SentimentDto.builder()
            .sentimentType(SentimentType.NEGATIVE)
            .score(-0.6)
            .positiveWordsCount(3)
            .negativeWordsCount(18)
            .analyzedAt(LocalDateTime.now())
            .build();

    // When
    Sentiment sentiment = sentimentMapper.toEntity(dto);

    // Then
    assertThat(sentiment).isNotNull();
    assertThat(sentiment.getId()).isNull(); // ID не должен маппиться
    assertThat(sentiment.getSentimentType()).isEqualTo(SentimentType.NEGATIVE);
    assertThat(sentiment.getScore()).isEqualTo(-0.6);
    assertThat(sentiment.getPositiveWordsCount()).isEqualTo(3);
    assertThat(sentiment.getNegativeWordsCount()).isEqualTo(18);
    assertThat(sentiment.getNews()).isNull(); // news не маппится
  }

  @Test
  @DisplayName("Should map list of entities to list of DTOs")
  void shouldMapEntityListToDtoList() {
    // Given
    News news = News.builder().id(1L).build();

    List<Sentiment> sentiments =
        List.of(
            Sentiment.builder()
                .id(1L)
                .sentimentType(SentimentType.POSITIVE)
                .score(0.7)
                .news(news)
                .build(),
            Sentiment.builder()
                .id(2L)
                .sentimentType(SentimentType.NEGATIVE)
                .score(-0.5)
                .news(news)
                .build());

    // When
    List<SentimentDto> dtos = sentimentMapper.toDtoList(sentiments);

    // Then
    assertThat(dtos).hasSize(2);
    assertThat(dtos.get(0).getSentimentType()).isEqualTo(SentimentType.POSITIVE);
    assertThat(dtos.get(1).getSentimentType()).isEqualTo(SentimentType.NEGATIVE);
  }

  @Test
  @DisplayName("Should update entity from DTO")
  void shouldUpdateEntityFromDto() {
    // Given
    Sentiment sentiment =
        Sentiment.builder()
            .id(1L)
            .sentimentType(SentimentType.NEUTRAL)
            .score(0.0)
            .positiveWordsCount(5)
            .negativeWordsCount(5)
            .build();

    SentimentDto dto =
        SentimentDto.builder()
            .sentimentType(SentimentType.POSITIVE)
            .score(0.9)
            .positiveWordsCount(20)
            .negativeWordsCount(1)
            .build();

    // When
    sentimentMapper.updateEntityFromDto(dto, sentiment);

    // Then
    assertThat(sentiment.getId()).isEqualTo(1L); // ID не изменился
    assertThat(sentiment.getSentimentType()).isEqualTo(SentimentType.POSITIVE);
    assertThat(sentiment.getScore()).isEqualTo(0.9);
    assertThat(sentiment.getPositiveWordsCount()).isEqualTo(20);
  }

  @Test
  @DisplayName("Should handle null values correctly")
  void shouldHandleNullValues() {
    // Given
    Sentiment sentiment = Sentiment.builder().sentimentType(SentimentType.NEUTRAL).build();

    // When
    SentimentDto dto = sentimentMapper.toDto(sentiment);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getSentimentType()).isEqualTo(SentimentType.NEUTRAL);
    assertThat(dto.getScore()).isNull();
  }
}
