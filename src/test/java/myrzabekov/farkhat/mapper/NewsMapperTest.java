package myrzabekov.farkhat.mapper;

import myrzabekov.farkhat.dto.NewsCreateDto;
import myrzabekov.farkhat.dto.NewsDto;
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
@DisplayName("NewsMapper Test")
class NewsMapperTest {

  @Autowired private NewsMapper newsMapper;

  @Test
  @DisplayName("Should map News entity to DTO")
  void shouldMapEntityToDto() {
    // Given
    Sentiment sentiment =
        Sentiment.builder().id(1L).sentimentType(SentimentType.POSITIVE).score(0.8).build();

    News news =
        News.builder()
            .id(1L)
            .title("Test News Title")
            .description("Test Description")
            .content("Test Content")
            .source("BBC")
            .url("https://bbc.com/test")
            .imageUrl("https://image.com/test.jpg")
            .publishedAt(LocalDateTime.now())
            .createdAt(LocalDateTime.now())
            .sentiment(sentiment)
            .build();

    // When
    NewsDto dto = newsMapper.toDto(news);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getId()).isEqualTo(1L);
    assertThat(dto.getTitle()).isEqualTo("Test News Title");
    assertThat(dto.getDescription()).isEqualTo("Test Description");
    assertThat(dto.getSource()).isEqualTo("BBC");
    assertThat(dto.getUrl()).isEqualTo("https://bbc.com/test");
    assertThat(dto.getSentiment()).isNotNull();
    assertThat(dto.getSentiment().getSentimentType()).isEqualTo(SentimentType.POSITIVE);
  }

  @Test
  @DisplayName("Should map NewsCreateDto to News entity")
  void shouldMapCreateDtoToEntity() {
    // Given
    NewsCreateDto createDto =
        NewsCreateDto.builder()
            .title("New Article")
            .description("Article Description")
            .content("Full article content")
            .source("Reuters")
            .url("https://reuters.com/article")
            .publishedAt(LocalDateTime.now())
            .build();

    // When
    News news = newsMapper.toEntity(createDto);

    // Then
    assertThat(news).isNotNull();
    assertThat(news.getId()).isNull(); // ID не должен устанавливаться
    assertThat(news.getTitle()).isEqualTo("New Article");
    assertThat(news.getDescription()).isEqualTo("Article Description");
    assertThat(news.getSource()).isEqualTo("Reuters");
    assertThat(news.getUrl()).isEqualTo("https://reuters.com/article");
    assertThat(news.getSentiment()).isNull();
    assertThat(news.getCreatedAt()).isNull(); // Временные метки null
  }

  @Test
  @DisplayName("Should map list of entities to list of DTOs")
  void shouldMapEntityListToDtoList() {
    // Given
    List<News> newsList =
        List.of(
            News.builder().id(1L).title("News 1").source("BBC").url("https://bbc.com/1").build(),
            News.builder().id(2L).title("News 2").source("CNN").url("https://cnn.com/2").build());

    // When
    List<NewsDto> dtos = newsMapper.toDtoList(newsList);

    // Then
    assertThat(dtos).hasSize(2);
    assertThat(dtos.get(0).getTitle()).isEqualTo("News 1");
    assertThat(dtos.get(0).getSource()).isEqualTo("BBC");
    assertThat(dtos.get(1).getTitle()).isEqualTo("News 2");
    assertThat(dtos.get(1).getSource()).isEqualTo("CNN");
  }

  @Test
  @DisplayName("Should map list of CreateDTOs to list of entities")
  void shouldMapCreateDtoListToEntityList() {
    // Given
    List<NewsCreateDto> createDtos =
        List.of(
            NewsCreateDto.builder()
                .title("News 1")
                .source("BBC")
                .url("https://bbc.com/1")
                .publishedAt(LocalDateTime.now())
                .build(),
            NewsCreateDto.builder()
                .title("News 2")
                .source("CNN")
                .url("https://cnn.com/2")
                .publishedAt(LocalDateTime.now())
                .build());

    // When
    List<News> newsList = newsMapper.toEntityList(createDtos);

    // Then
    assertThat(newsList).hasSize(2);
    assertThat(newsList.get(0).getTitle()).isEqualTo("News 1");
    assertThat(newsList.get(1).getTitle()).isEqualTo("News 2");
  }

  @Test
  @DisplayName("Should update entity from DTO")
  void shouldUpdateEntityFromDto() {
    // Given
    News news =
        News.builder()
            .id(1L)
            .title("Old Title")
            .description("Old Description")
            .source("BBC")
            .createdAt(LocalDateTime.now())
            .build();

    NewsDto dto =
        NewsDto.builder()
            .title("New Title")
            .description("New Description")
            .content("New Content")
            .build();

    // When
    newsMapper.updateEntityFromDto(dto, news);

    // Then
    assertThat(news.getId()).isEqualTo(1L); // ID не изменился
    assertThat(news.getTitle()).isEqualTo("New Title");
    assertThat(news.getDescription()).isEqualTo("New Description");
    assertThat(news.getContent()).isEqualTo("New Content");
    assertThat(news.getSource()).isEqualTo("BBC"); // Осталось прежним
  }

  @Test
  @DisplayName("Should handle News without Sentiment")
  void shouldHandleNewsWithoutSentiment() {
    // Given
    News news = News.builder().id(1L).title("News without sentiment").source("Reuters").build();

    // When
    NewsDto dto = newsMapper.toDto(news);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getSentiment()).isNull();
    assertThat(dto.hasSentimentAnalysis()).isFalse();
  }

  @Test
  @DisplayName("Should partially update entity ignoring null values")
  void shouldPartiallyUpdateEntity() {
    // Given
    News news =
        News.builder()
            .id(1L)
            .title("Original Title")
            .description("Original Description")
            .content("Original Content")
            .source("BBC")
            .build();

    NewsCreateDto updateDto =
        NewsCreateDto.builder()
            .title("Updated Title")
            .description(null) // Не должно перезаписать
            .build();

    // When
    newsMapper.updateEntityFromCreateDto(updateDto, news);

    // Then
    assertThat(news.getTitle()).isEqualTo("Updated Title");
    assertThat(news.getDescription()).isEqualTo("Original Description"); // Осталось
    assertThat(news.getContent()).isEqualTo("Original Content");
  }
}
