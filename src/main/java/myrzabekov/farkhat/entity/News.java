package myrzabekov.farkhat.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "news",
    indexes = {
      @Index(name = "idx_news_published_at", columnList = "published_at"),
      @Index(name = "idx_news_source", columnList = "source"),
      @Index(name = "idx_news_created_at", columnList = "created_at")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class News {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "title", nullable = false, length = 500)
  private String title;

  @Column(name = "description", columnDefinition = "TEXT")
  private String description;

  @Column(name = "content", columnDefinition = "TEXT")
  private String content;

  @Column(name = "source", length = 100)
  private String source;

  @Column(name = "image_url", length = 1000)
  private String imageUrl;

  @Column(name = "url", length = 1000, unique = true)
  private String url;

  @Column(name = "published_at")
  private LocalDateTime publishedAt;

  @CreationTimestamp
  @Column(name = "created_At", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_At")
  private LocalDateTime updatedAt;

  @OneToOne(mappedBy = "news", cascade = CascadeType.ALL, orphanRemoval = true)
  private Sentiment sentiment;

  public boolean hasSentimentAnalysis() {
    return sentiment != null;
  }

  public String getFullText() {
    StringBuilder fullText = new StringBuilder();
    if (title != null && !title.isEmpty()) {
      fullText.append(title).append(" ");
    }
    if (description != null && !description.isEmpty()) {
      fullText.append(description).append(" ");
    }
    if (content != null && !content.isEmpty()) {
      fullText.append(content).append(" ");
    }
    return fullText.toString().trim();
  }

  @Override
  public String toString() {
    return String.format(
        "News{id=%d, title='%s', source='%s', publishedAt=%s, hasSentiment=%s}",
        id, title, source, publishedAt, hasSentimentAnalysis());
  }
}
