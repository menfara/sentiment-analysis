package myrzabekov.farkhat.service.impl;

import myrzabekov.farkhat.dto.NewsCreateDto;
import myrzabekov.farkhat.dto.NewsDto;
import myrzabekov.farkhat.entity.News;
import myrzabekov.farkhat.exception.NewsNotFoundException;
import myrzabekov.farkhat.mapper.NewsMapper;
import myrzabekov.farkhat.repository.NewsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NewsService Implementation Test")
class NewsServiceImplTest {

  @Mock private NewsRepository newsRepository;

  @Mock private NewsMapper newsMapper;

  @InjectMocks private NewsServiceImpl newsService;

  private News testNews;
  private NewsDto testNewsDto;
  private NewsCreateDto testNewsCreateDto;

  @BeforeEach
  void setUp() {
    testNews =
        News.builder()
            .id(1L)
            .title("Test News Title")
            .description("Test Description")
            .content("Test Content")
            .source("BBC")
            .url("https://bbc.com/test-news")
            .publishedAt(LocalDateTime.now())
            .build();

    testNewsDto =
        NewsDto.builder()
            .id(1L)
            .title("Test News Title")
            .description("Test Description")
            .content("Test Content")
            .source("BBC")
            .url("https://bbc.com/test-news")
            .publishedAt(LocalDateTime.now())
            .build();

    testNewsCreateDto =
        NewsCreateDto.builder()
            .title("Test News Title")
            .description("Test Description")
            .content("Test Content")
            .source("BBC")
            .url("https://bbc.com/test-news")
            .publishedAt(LocalDateTime.now())
            .build();
  }

  @Test
  @DisplayName("Should create news successfully")
  void shouldCreateNews() {
    // Given
    when(newsRepository.existsByUrl(testNewsCreateDto.getUrl())).thenReturn(false);
    when(newsMapper.toEntity(testNewsCreateDto)).thenReturn(testNews);
    when(newsRepository.save(testNews)).thenReturn(testNews);
    when(newsMapper.toDto(testNews)).thenReturn(testNewsDto);

    // When
    NewsDto result = newsService.createNews(testNewsCreateDto);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getTitle()).isEqualTo("Test News Title");
    verify(newsRepository).existsByUrl(testNewsCreateDto.getUrl());
    verify(newsRepository).save(testNews);
  }

  @Test
  @DisplayName("Should throw exception when creating duplicate news")
  void shouldThrowExceptionWhenCreatingDuplicateNews() {
    // Given
    when(newsRepository.existsByUrl(testNewsCreateDto.getUrl())).thenReturn(true);

    // When & Then
    assertThatThrownBy(() -> newsService.createNews(testNewsCreateDto))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("already exists");

    verify(newsRepository, never()).save(any());
  }

  @Test
  @DisplayName("Should save news (create or update)")
  void shouldSaveNews() {
    // Given - URL не существует, создаем новую
    when(newsRepository.findByUrl(testNewsCreateDto.getUrl())).thenReturn(Optional.empty());
    when(newsRepository.existsByUrl(testNewsCreateDto.getUrl())).thenReturn(false);
    when(newsMapper.toEntity(testNewsCreateDto)).thenReturn(testNews);
    when(newsRepository.save(testNews)).thenReturn(testNews);
    when(newsMapper.toDto(testNews)).thenReturn(testNewsDto);

    // When
    NewsDto result = newsService.saveNews(testNewsCreateDto);

    // Then
    assertThat(result).isNotNull();
    verify(newsRepository).findByUrl(testNewsCreateDto.getUrl());
  }

  @Test
  @DisplayName("Should get news by ID")
  void shouldGetNewsById() {
    // Given
    when(newsRepository.findById(1L)).thenReturn(Optional.of(testNews));
    when(newsMapper.toDto(testNews)).thenReturn(testNewsDto);

    // When
    NewsDto result = newsService.getNewsById(1L);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(1L);
    verify(newsRepository).findById(1L);
  }

  @Test
  @DisplayName("Should throw exception when news not found")
  void shouldThrowExceptionWhenNewsNotFound() {
    // Given
    when(newsRepository.findById(999L)).thenReturn(Optional.empty());

    // When & Then
    assertThatThrownBy(() -> newsService.getNewsById(999L))
        .isInstanceOf(NewsNotFoundException.class)
        .hasMessageContaining("News not found");
  }

  @Test
  @DisplayName("Should get all news with pagination")
  void shouldGetAllNewsWithPagination() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    Page<News> newsPage = new PageImpl<>(List.of(testNews));

    when(newsRepository.findAllByOrderByPublishedAtDesc(pageable)).thenReturn(newsPage);
    when(newsMapper.toDto(testNews)).thenReturn(testNewsDto);

    // When
    Page<NewsDto> result = newsService.getAllNews(pageable);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(1);
    verify(newsRepository).findAllByOrderByPublishedAtDesc(pageable);
  }

  @Test
  @DisplayName("Should get all news without pagination")
  void shouldGetAllNewsWithoutPagination() {
    // Given
    List<News> newsList = List.of(testNews);
    when(newsRepository.findAllByOrderByPublishedAtDesc()).thenReturn(newsList);
    when(newsMapper.toDtoList(newsList)).thenReturn(List.of(testNewsDto));

    // When
    List<NewsDto> result = newsService.getAllNews();

    // Then
    assertThat(result).hasSize(1);
    verify(newsRepository).findAllByOrderByPublishedAtDesc();
  }

  @Test
  @DisplayName("Should search news by title")
  void shouldSearchNewsByTitle() {
    // Given
    String keyword = "Test";
    List<News> newsList = List.of(testNews);
    when(newsRepository.findByTitleContainingIgnoreCase(keyword)).thenReturn(newsList);
    when(newsMapper.toDtoList(newsList)).thenReturn(List.of(testNewsDto));

    // When
    List<NewsDto> result = newsService.searchNewsByTitle(keyword);

    // Then
    assertThat(result).hasSize(1);
    verify(newsRepository).findByTitleContainingIgnoreCase(keyword);
  }

  @Test
  @DisplayName("Should throw exception when search keyword is empty")
  void shouldThrowExceptionWhenSearchKeywordIsEmpty() {
    // When & Then
    assertThatThrownBy(() -> newsService.searchNewsByTitle(""))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("cannot be empty");
  }

  @Test
  @DisplayName("Should get news by source")
  void shouldGetNewsBySource() {
    // Given
    String source = "BBC";
    List<News> newsList = List.of(testNews);
    when(newsRepository.findBySource(source)).thenReturn(newsList);
    when(newsMapper.toDtoList(newsList)).thenReturn(List.of(testNewsDto));

    // When
    List<NewsDto> result = newsService.getNewsBySource(source);

    // Then
    assertThat(result).hasSize(1);
    verify(newsRepository).findBySource(source);
  }

  @Test
  @DisplayName("Should get news by date range")
  void shouldGetNewsByDateRange() {
    // Given
    LocalDateTime start = LocalDateTime.now().minusDays(7);
    LocalDateTime end = LocalDateTime.now();
    List<News> newsList = List.of(testNews);

    when(newsRepository.findByPublishedAtBetween(start, end)).thenReturn(newsList);
    when(newsMapper.toDtoList(newsList)).thenReturn(List.of(testNewsDto));

    // When
    List<NewsDto> result = newsService.getNewsByDateRange(start, end);

    // Then
    assertThat(result).hasSize(1);
    verify(newsRepository).findByPublishedAtBetween(start, end);
  }

  @Test
  @DisplayName("Should throw exception when start date is after end date")
  void shouldThrowExceptionWhenInvalidDateRange() {
    // Given
    LocalDateTime start = LocalDateTime.now();
    LocalDateTime end = LocalDateTime.now().minusDays(7);

    // When & Then
    assertThatThrownBy(() -> newsService.getNewsByDateRange(start, end))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("must be before");
  }

  @Test
  @DisplayName("Should get latest news with limit")
  void shouldGetLatestNews() {
    // Given
    int limit = 5;
    Pageable pageable = PageRequest.of(0, limit);
    Page<News> newsPage = new PageImpl<>(List.of(testNews));

    when(newsRepository.findAllByOrderByPublishedAtDesc(pageable)).thenReturn(newsPage);
    when(newsMapper.toDtoList(anyList())).thenReturn(List.of(testNewsDto));

    // When
    List<NewsDto> result = newsService.getLatestNews(limit);

    // Then
    assertThat(result).hasSize(1);
    verify(newsRepository).findAllByOrderByPublishedAtDesc(pageable);
  }

  @Test
  @DisplayName("Should update news")
  void shouldUpdateNews() {
    // Given
    when(newsRepository.findById(1L)).thenReturn(Optional.of(testNews));
    when(newsRepository.save(testNews)).thenReturn(testNews);
    when(newsMapper.toDto(testNews)).thenReturn(testNewsDto);

    // When
    NewsDto result = newsService.updateNews(1L, testNewsCreateDto);

    // Then
    assertThat(result).isNotNull();
    verify(newsMapper).updateEntityFromCreateDto(testNewsCreateDto, testNews);
    verify(newsRepository).save(testNews);
  }

  @Test
  @DisplayName("Should delete news")
  void shouldDeleteNews() {
    // Given
    when(newsRepository.existsById(1L)).thenReturn(true);

    // When
    newsService.deleteNews(1L);

    // Then
    verify(newsRepository).deleteById(1L);
  }

  @Test
  @DisplayName("Should throw exception when deleting non-existent news")
  void shouldThrowExceptionWhenDeletingNonExistentNews() {
    // Given
    when(newsRepository.existsById(999L)).thenReturn(false);

    // When & Then
    assertThatThrownBy(() -> newsService.deleteNews(999L))
        .isInstanceOf(NewsNotFoundException.class);
  }

  @Test
  @DisplayName("Should delete old news")
  void shouldDeleteOldNews() {
    // Given
    LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
    when(newsRepository.deleteByPublishedAtBefore(cutoffDate)).thenReturn(5);

    // When
    long deletedCount = newsService.deleteOldNews(cutoffDate);

    // Then
    assertThat(deletedCount).isEqualTo(5L);
    verify(newsRepository).deleteByPublishedAtBefore(cutoffDate);
  }

  @Test
  @DisplayName("Should check if news exists by URL")
  void shouldCheckIfNewsExistsByUrl() {
    // Given
    String url = "https://bbc.com/test";
    when(newsRepository.existsByUrl(url)).thenReturn(true);

    // When
    boolean exists = newsService.existsByUrl(url);

    // Then
    assertThat(exists).isTrue();
    verify(newsRepository).existsByUrl(url);
  }

  @Test
  @DisplayName("Should count all news")
  void shouldCountAllNews() {
    // Given
    when(newsRepository.count()).thenReturn(100L);

    // When
    long count = newsService.countAllNews();

    // Then
    assertThat(count).isEqualTo(100L);
    verify(newsRepository).count();
  }

  @Test
  @DisplayName("Should count news by source")
  void shouldCountNewsBySource() {
    // Given
    String source = "BBC";
    when(newsRepository.countBySource(source)).thenReturn(25L);

    // When
    long count = newsService.countBySource(source);

    // Then
    assertThat(count).isEqualTo(25L);
    verify(newsRepository).countBySource(source);
  }
}
