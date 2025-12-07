package myrzabekov.farkhat.repository;

import jakarta.transaction.Transactional;
import myrzabekov.farkhat.entity.Sentiment;
import myrzabekov.farkhat.entity.SentimentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Repository для работы с анализом тональности */
@Repository
public interface SentimentRepository extends JpaRepository<Sentiment, Long> {

  /** Поиск анализа тональности по ID новости */
  Optional<Sentiment> findByNewsId(Long newsId);

  /** Проверка существования анализа для новости */
  boolean existsByNewsId(Long newsId);

  /** Поиск всех анализов по типу тональности */
  List<Sentiment> findBySentimentType(SentimentType sentimentType);

  /** Подсчет количества анализов по типу тональности */
  long countBySentimentType(SentimentType sentimentType);

  /** Поиск анализов, проведенных в заданном диапазоне дат */
  List<Sentiment> findByAnalyzedAtBetween(LocalDateTime start, LocalDateTime end);

  /** Поиск анализов с оценкой выше заданного порога */
  List<Sentiment> findByScoreGreaterThan(Double threshold);

  /** Поиск анализов с оценкой ниже заданного порога */
  List<Sentiment> findByScoreLessThan(Double threshold);

  /** Вычисление средней оценки по типу тональности */
  @Query("SELECT AVG(s.score) FROM Sentiment s WHERE s.sentimentType = :type")
  Double findAverageScoreBySentimentType(@Param("type") SentimentType type);

  /** Получение распределения по типам тональности Возвращает список [SentimentType, count] */
  @Query("SELECT s.sentimentType, COUNT(s) FROM Sentiment s GROUP BY s.sentimentType")
  List<Object[]> getSentimentDistribution();

  /** Удаление анализа по ID новости */
  @Modifying
  @Query("DELETE FROM Sentiment s WHERE s.news.id = :newsId")
  int deleteByNewsId(@Param("newsId") Long newsId);
}
