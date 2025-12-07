package myrzabekov.farkhat.entity;

import jakarta.persistence.*;
import lombok.*;
import myrzabekov.farkhat.util.SentimentUtil;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "sentiment",
    indexes = {
      @Index(name = "idx_sentiment_type", columnList = "sentiment_type"),
      @Index(name = "idx_sentiment_analyzed_at", columnList = "analyzed_at"),
      @Index(name = "idx_sentiment_score", columnList = "score")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Sentiment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "sentiment_type", nullable = false, length = 20)
  private SentimentType sentimentType;

  @Column(name = "score", nullable = false)
  private Double score;

  @Column(name = "positive_words_count")
  private Integer positiveWordsCount;

  @Column(name = "negative_words_count")
  private Integer negativeWordsCount;

  @CreationTimestamp
  @Column(name = "analyzed_at", nullable = false, updatable = false)
  private LocalDateTime analyzedAt;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "news_id", nullable = false, unique = true)
  private News news;

  public void setNews(News news) {
    this.news = news;
    if (news != null && news.getSentiment() != this) {
      news.setSentiment(this);
    }
  }
}
