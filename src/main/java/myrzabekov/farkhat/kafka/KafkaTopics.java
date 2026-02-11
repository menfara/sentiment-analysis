package myrzabekov.farkhat.kafka;

/**
 * Константы для имен Kafka топиков
 * Централизованное управление названиями топиков
 */
public final class KafkaTopics {

  /** Основной топик для анализа тональности новостей */
  public static final String NEWS_SENTIMENT_ANALYSIS = "news-sentiment-analysis";

  /** Dead Letter Topic - для сообщений, которые не удалось обработать */
  public static final String NEWS_SENTIMENT_DLT = "news-sentiment-analysis-dlt";

  /** Топик для событий завершения анализа (опционально для будущего расширения) */
  public static final String SENTIMENT_COMPLETED = "sentiment-analysis-completed";

  // Private constructor to prevent instantiation
  private KafkaTopics() {
    throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
  }
}
