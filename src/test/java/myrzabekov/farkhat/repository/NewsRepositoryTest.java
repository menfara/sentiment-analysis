package myrzabekov.farkhat.repository;

import myrzabekov.farkhat.entity.News;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("NewsRepository Test")
public class NewsRepositoryTest {
  @Autowired private NewsRepository newsRepository;

  private News news1;
  private News news2;
  private News news3;

  @BeforeEach
  void setUp() {
    newsRepository.deleteAll();

    news1 =
        News.builder()
            .title("Bitcoin reaches new all-time high")
            .description("Cryptocurrency market celebrates")
            .content("Bitcoin has reached a new record price...")
            .source("CoinDesk")
            .url("https://coindesk.com/bitcoin-ath-2024")
            .publishedAt(LocalDateTime.now().minusHours(2))
            .createdAt(LocalDateTime.now())
            .build();

    news2 =
        News.builder()
            .title("Tesla stock drops after earnings report")
            .description("Market reacts negatively")
            .content("Tesla shares fell 5% after quarterly report...")
            .source("Bloomberg")
            .url("https://bloomberg.com/tesla-drops")
            .publishedAt(LocalDateTime.now().minusDays(1))
            .createdAt(LocalDateTime.now())
            .build();

    news3 =
        News.builder()
            .title("Bitcoin mining difficulty increases")
            .description("Network adjustment completed")
            .content("Bitcoin network difficulty has increased...")
            .source("CoinTelegraph")
            .url("https://cointelegraph.com/bitcoin-difficulty")
            .publishedAt(LocalDateTime.now().minusHours(5))
            .createdAt(LocalDateTime.now())
            .build();

    newsRepository.saveAll(List.of(news1, news2, news3));
  }

  @Test
  @DisplayName("Should save and find news by id")
  void shouldSaveAndFindNewsById() {
    Optional<News> found = newsRepository.findById(news1.getId());
    assertThat(found).isPresent();
    assertThat(found.get().getTitle()).isEqualTo("Bitcoin reaches new all-time high");
    assertThat(found.get().getDescription()).isEqualTo("Cryptocurrency market celebrates");
    assertThat(found.get().getSource()).isEqualTo("CoinDesk");
  }

  @Test
  @DisplayName("Should find news by URL")
  void shouldFindNewsByUrl() {
    Optional<News> found = newsRepository.findByUrl("https://coindesk.com/bitcoin-ath-2024");

    assertThat(found).isPresent();
    assertThat(found.get().getTitle()).isEqualTo("Bitcoin reaches new all-time high");
  }

  @DisplayName("Should check if news exists by URL")
  void shouldCheckIfNewsExistsByUrl() {
    // When
    boolean exists = newsRepository.existsByUrl("https://coindesk.com/bitcoin-ath-2024");
    boolean notExists = newsRepository.existsByUrl("https://example.com/not-exists");

    // Then
    assertThat(exists).isTrue();
    assertThat(notExists).isFalse();
  }

  @Test
  @DisplayName("Should find news by title containing keyword")
  void shouldFindNewsByTitleContaining() {
    // When
    List<News> bitcoinNews = newsRepository.findByTitleContainingIgnoreCase("bitcoin");

    // Then
    assertThat(bitcoinNews).hasSize(2);
    assertThat(bitcoinNews)
        .extracting(News::getTitle)
        .allMatch(title -> title.toLowerCase().contains("bitcoin"));
  }

  @Test
  @DisplayName("Should find news by source")
  void shouldFindNewsBySource() {
    // When
    List<News> coinDeskNews = newsRepository.findBySource("CoinDesk");

    // Then
    assertThat(coinDeskNews).hasSize(1);
    assertThat(coinDeskNews.get(0).getSource()).isEqualTo("CoinDesk");
  }

  @Test
  @DisplayName("Should find news published between dates")
  void shouldFindNewsPublishedBetween() {
    // Given
    LocalDateTime start = LocalDateTime.now().minusHours(6);
    LocalDateTime end = LocalDateTime.now();

    // When
    List<News> recentNews = newsRepository.findByPublishedAtBetween(start, end);

    // Then
    assertThat(recentNews).hasSize(2); // news1 и news3
  }

  @Test
  @DisplayName("Should find all news ordered by published date desc")
  void shouldFindAllOrderedByPublishedAtDesc() {
    // When
    List<News> orderedNews = newsRepository.findAllByOrderByPublishedAtDesc();

    // Then
    assertThat(orderedNews).hasSize(3);
    assertThat(orderedNews.get(0).getTitle()).isEqualTo("Bitcoin reaches new all-time high");
    assertThat(orderedNews.get(2).getTitle()).isEqualTo("Tesla stock drops after earnings report");
  }

  @Test
  @DisplayName("Should find news by source and date range")
  void shouldFindBySourceAndPublishedAtBetween() {
    // Given
    LocalDateTime start = LocalDateTime.now().minusDays(2);
    LocalDateTime end = LocalDateTime.now();

    // When
    List<News> news = newsRepository.findBySourceAndPublishedAtBetween("CoinDesk", start, end);

    // Then
    assertThat(news).hasSize(1);
    assertThat(news.get(0).getSource()).isEqualTo("CoinDesk");
  }

  @Test
  @DisplayName("Should find top N recent news with pagination")
  void shouldFindTopRecentNewsWithPagination() {
    // Given
    Pageable pageable = PageRequest.of(0, 2);

    // When
    Page<News> newsPage = newsRepository.findAllByOrderByPublishedAtDesc(pageable);

    // Then
    assertThat(newsPage.getContent()).hasSize(2);
    assertThat(newsPage.getTotalElements()).isEqualTo(3);
    assertThat(newsPage.getTotalPages()).isEqualTo(2);
  }

  @Test
  @DisplayName("Should count news by source")
  void shouldCountNewsBySource() {
    // When
    long count = newsRepository.countBySource("CoinDesk");

    // Then
    assertThat(count).isEqualTo(1);
  }

  @Test
  @DisplayName("Should delete news older than specified date")
  void shouldDeleteOldNews() {
    // Given
    LocalDateTime cutoffDate = LocalDateTime.now().minusHours(12);

    // When
    long deletedCount = newsRepository.deleteByPublishedAtBefore(cutoffDate);

    // Then
    assertThat(deletedCount).isEqualTo(1); // только news2
    assertThat(newsRepository.count()).isEqualTo(2);
  }
}
