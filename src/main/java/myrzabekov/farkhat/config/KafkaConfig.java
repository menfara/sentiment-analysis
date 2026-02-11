package myrzabekov.farkhat.config;

import myrzabekov.farkhat.dto.NewsDto;
import myrzabekov.farkhat.kafka.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Конфигурация Apache Kafka
 * Настройка Producer и Consumer для работы с новостями
 */
@Configuration
public class KafkaConfig {

  @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
  private String bootstrapServers;

  @Value("${spring.kafka.consumer.group-id:sentiment-analyzer-group}")
  private String consumerGroupId;

  /**
   * Конфигурация Producer для отправки сообщений
   */
  @Bean
  public ProducerFactory<String, NewsDto> producerFactory() {
    Map<String, Object> configProps = new HashMap<>();
    
    // Основные настройки
    configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
    configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    
    // Настройки надежности
    configProps.put(ProducerConfig.ACKS_CONFIG, "all"); // Ждать подтверждения от всех реплик
    configProps.put(ProducerConfig.RETRIES_CONFIG, 3); // Повторные попытки отправки
    configProps.put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, 1000); // Задержка между попытками
    
    // Настройки производительности
    configProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384); // Размер батча
    configProps.put(ProducerConfig.LINGER_MS_CONFIG, 10); // Задержка перед отправкой батча
    configProps.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432); // Буфер памяти
    
    // Настройки таймаутов
    configProps.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
    configProps.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 120000);
    
    // Идемпотентность для предотвращения дубликатов
    configProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
    
    return new DefaultKafkaProducerFactory<>(configProps);
  }

  /**
   * KafkaTemplate для отправки сообщений
   */
  @Bean
  public KafkaTemplate<String, NewsDto> kafkaTemplate() {
    return new KafkaTemplate<>(producerFactory());
  }

  /**
   * Создание топика для анализа тональности новостей
   * Топик создается автоматически при старте приложения если не существует
   */
  @Bean
  public NewTopic newsSentimentAnalysisTopic() {
    return TopicBuilder.name(KafkaTopics.NEWS_SENTIMENT_ANALYSIS)
        .partitions(3)  // 3 партиции для параллельной обработки
        .replicas(1)    // 1 реплика (для production рекомендуется 3)
        .config("retention.ms", "604800000")  // 7 days retention
        .config("segment.ms", "86400000")     // 1 day segments
        .build();
  }

  /**
   * Создание Dead Letter Topic для обработки ошибок
   */
  @Bean
  public NewTopic newsSentimentDltTopic() {
    return TopicBuilder.name(KafkaTopics.NEWS_SENTIMENT_DLT)
        .partitions(1)
        .replicas(1)
        .config("retention.ms", "2592000000")  // 30 days retention for DLT
        .build();
  }

  /**
   * Создание топика для событий завершения анализа (опционально)
   */
  @Bean
  public NewTopic sentimentCompletedTopic() {
    return TopicBuilder.name(KafkaTopics.SENTIMENT_COMPLETED)
        .partitions(1)
        .replicas(1)
        .config("retention.ms", "86400000")  // 1 day retention
        .build();
  }

  /**
   * Конфигурация Consumer для приема сообщений
   */
  @Bean
  public ConsumerFactory<String, NewsDto> consumerFactory() {
    Map<String, Object> configProps = new HashMap<>();
    
    // Основные настройки
    configProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
    configProps.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);
    
    // Настройки десериализации с обработкой ошибок
    configProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
    configProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
    configProps.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
    
    // Настройки JsonDeserializer
    configProps.put(JsonDeserializer.TRUSTED_PACKAGES, "myrzabekov.farkhat.dto");
    configProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE, NewsDto.class.getName());
    configProps.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);
    
    // Стратегия чтения offset
    configProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
    
    // Настройки коммита offset
    configProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);
    configProps.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, 5000);
    
    // Настройки производительности
    configProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 10); // Максимум записей за один poll
    configProps.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 300000); // 5 минут на обработку
    configProps.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, 30000);
    configProps.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 10000);
    
    return new DefaultKafkaConsumerFactory<>(
        configProps,
        new StringDeserializer(),
        new ErrorHandlingDeserializer<>(new JsonDeserializer<>(NewsDto.class)));
  }

  /**
   * Listener Container Factory для @KafkaListener
   * Настройка параллельной обработки и обработки ошибок
   */
  @Bean
  public ConcurrentKafkaListenerContainerFactory<String, NewsDto> kafkaListenerContainerFactory() {
    ConcurrentKafkaListenerContainerFactory<String, NewsDto> factory =
        new ConcurrentKafkaListenerContainerFactory<>();
    
    factory.setConsumerFactory(consumerFactory());
    
    // Параллельная обработка (3 потока)
    factory.setConcurrency(3);
    
    // Автозапуск
    factory.setAutoStartup(true);
    
    return factory;
  }
}
