package myrzabekov.farkhat.repository;

import jakarta.transaction.Transactional;
import myrzabekov.farkhat.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Repository для работы с новостями */
@Repository
public interface NewsRepository extends JpaRepository<News, Long> {

  /** Поиск новости по URL (для проверки дубликатов) */
  Optional<News> findByUrl(String url);

  /** Проверка существования новости по URL */
  boolean existsByUrl(String url);

  /** Поиск новостей по ключевому слову в заголовке (без учета регистра) */
  List<News> findByTitleContainingIgnoreCase(String keyword);

  /** Поиск новостей по источнику */
  List<News> findBySource(String source);

  /** Поиск новостей опубликованных в заданном диапазоне дат */
  List<News> findByPublishedAtBetween(LocalDateTime start, LocalDateTime end);

  /** Получить все новости, отсортированные по дате публикации (новые первые) */
  List<News> findAllByOrderByPublishedAtDesc();

  /** Получить все новости с пагинацией, отсортированные по дате публикации */
  Page<News> findAllByOrderByPublishedAtDesc(Pageable pageable);

  /** Поиск новостей по источнику и диапазону дат */
  List<News> findBySourceAndPublishedAtBetween(
      String source, LocalDateTime start, LocalDateTime end);

  /** Подсчет количества новостей от конкретного источника */
  long countBySource(String source);

  /** Удаление старых новостей (опубликованных до указанной даты) */
  @Modifying
  @Transactional
  @Query("delete from News n where n.publishedAt < :date")
  int deleteByPublishedAtBefore(@Param("date") LocalDateTime date);
}
