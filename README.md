# News Sentiment Analysis System

## 📋 Описание проекта

Система для автоматического сбора новостей из внешних API, анализа их тональности (позитив/негатив/нейтрально) с использованием Apache Kafka для асинхронной обработки и визуализации результатов в веб-интерфейсе.

## 🏗️ Архитектура системы

### Общая схема работы

```
External News API → Scheduler → NewsService → Kafka Producer → Topic "new_news_item"
                                                                        ↓
                                                                Kafka Consumer
                                                                        ↓
                                                              SentimentAnalyzer
                                                                        ↓
                                                              SentimentService → DB
```

## 📦 Структура пакетов и назначение классов

### 1. `config/` - Конфигурационные классы

#### `SecurityConfig.java`
- Конфигурация Spring Security
- Настройка CORS политик
- Определение публичных эндпоинтов
- Настройка базовой аутентификации (если требуется)

#### `KafkaConfig.java`
- Конфигурация Kafka Producer и Consumer
- Настройка сериализаторов/десериализаторов
- Определение connection properties
- Настройка listener containers

#### `OpenApiConfig.java`
- Конфигурация Swagger/OpenAPI документации
- Описание API эндпоинтов
- Настройка UI интерфейса документации

#### `SchedulerConfig.java`
- Включение поддержки @Scheduled аннотаций
- Конфигурация thread pool для задач
- Настройка параметров планировщика

#### `CorsConfig.java`
- Настройка Cross-Origin Resource Sharing
- Определение разрешенных origins
- Настройка методов и заголовков

---

### 2. `controller/` - REST контроллеры

#### `NewsController.java`
**Назначение**: Обработка HTTP запросов для работы с новостями
- `GET /api/news` - получение списка новостей (с пагинацией)
- `GET /api/news/{id}` - получение конкретной новости
- `GET /api/news/search` - поиск новостей по ключевым словам
- `POST /api/news/fetch` - ручной запуск сбора новостей

#### `SentimentController.java`
**Назначение**: Работа с результатами анализа тональности
- `GET /api/sentiment/{newsId}` - получение анализа для новости
- `GET /api/sentiment/stats` - общая статистика по тональности

#### `StatisticsController.java`
**Назначение**: Предоставление аналитических данных
- `GET /api/statistics/daily` - статистика за день
- `GET /api/statistics/weekly` - статистика за неделю
- `GET /api/statistics/sentiment-distribution` - распределение по тональности

---

### 3. `dto/` - Data Transfer Objects

#### `NewsDto.java`
```java
// Полное представление новости для клиента
- id: Long
- title: String
- description: String
- content: String
- source: String
- url: String
- publishedAt: LocalDateTime
- sentiment: SentimentDto
- createdAt: LocalDateTime
```

#### `NewsCreateDto.java`
```java
// DTO для создания новости (от внешнего API)
- title: String
- description: String
- content: String
- source: String
- url: String
- publishedAt: LocalDateTime
```

#### `SentimentDto.java`
```java
// Результат анализа тональности
- id: Long
- newsId: Long
- sentimentType: String (POSITIVE/NEGATIVE/NEUTRAL)
- score: Double (от -1.0 до 1.0)
- analyzedAt: LocalDateTime
```

#### `StatisticsDto.java`
```java
// Статистика для дашборда
- totalNews: Integer
- positiveCount: Integer
- negativeCount: Integer
- neutralCount: Integer
- averageScore: Double
- period: String
```

#### `ErrorResponse.java`
```java
// Стандартизированный ответ об ошибке
- timestamp: LocalDateTime
- status: Integer
- error: String
- message: String
- path: String
```

---

### 4. `entity/` - JPA сущности

#### `News.java`
**Назначение**: Представление новости в базе данных
```java
@Entity
@Table(name = "news")
- id: Long (PK, auto-generated)
- title: String (not null)
- description: Text
- content: Text
- source: String
- url: String (unique)
- publishedAt: LocalDateTime
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
- sentiment: Sentiment (OneToOne)
```

#### `Sentiment.java`
**Назначение**: Хранение результатов анализа тональности
```java
@Entity
@Table(name = "sentiment")
- id: Long (PK, auto-generated)
- newsId: Long (FK, unique)
- sentimentType: SentimentType (ENUM)
- score: Double
- analyzedAt: LocalDateTime
- news: News (OneToOne)
```

---

### 5. `exception/` - Обработка исключений

#### `GlobalExceptionHandler.java`
**Назначение**: Централизованная обработка исключений
- `@ExceptionHandler` методы для разных типов ошибок
- Форматирование ответов об ошибках
- Логирование исключений

#### `NewsNotFoundException.java`
```java
// Кастомное исключение - новость не найдена
extends RuntimeException
```

#### `ExternalApiException.java`
```java
// Ошибки при работе с внешними API
extends RuntimeException
```

---

### 6. `mapper/` - MapStruct маперы

#### `NewsMapper.java`
**Назначение**: Преобразование между Entity и DTO
```java
@Mapper(componentModel = "spring")
- toDto(News entity): NewsDto
- toEntity(NewsCreateDto dto): News
- toDtoList(List<News>): List<NewsDto>
```

#### `SentimentMapper.java`
**Назначение**: Преобразование сущностей тональности
```java
@Mapper(componentModel = "spring")
- toDto(Sentiment entity): SentimentDto
- toEntity(SentimentDto dto): Sentiment
```

---

### 7. `repository/` - Репозитории

#### `NewsRepository.java`
```java
extends JpaRepository<News, Long>
- findBySourceAndPublishedAtBetween()
- findByTitleContaining()
- findAllByOrderByPublishedAtDesc()
- existsByUrl(String url): boolean
```

#### `SentimentRepository.java`
```java
extends JpaRepository<Sentiment, Long>
- findByNewsId(Long newsId)
- countBySentimentType(SentimentType type)
- findByAnalyzedAtBetween()
```

---

### 8. `service/` и `service/impl/` - Бизнес-логика

#### `NewsService.java` / `NewsServiceImpl.java`
**Назначение**: Управление новостями
```java
Методы:
- saveNews(NewsCreateDto): NewsDto
- getAllNews(Pageable): Page<NewsDto>
- getNewsById(Long): NewsDto
- searchNews(String keyword): List<NewsDto>
- deleteOldNews(LocalDateTime before): void
```

#### `SentimentService.java` / `SentimentServiceImpl.java`
**Назначение**: Работа с анализом тональности
```java
Методы:
- analyzeSentiment(Long newsId): SentimentDto
- getSentimentByNewsId(Long): SentimentDto
- saveSentiment(SentimentDto): SentimentDto
```

#### `NewsApiService.java` / `NewsApiServiceImpl.java`
**Назначение**: Интеграция с внешними News API
```java
Методы:
- fetchLatestNews(): List<NewsCreateDto>
- fetchNewsByCategory(String category): List<NewsCreateDto>
- fetchNewsByKeyword(String keyword): List<NewsCreateDto>
```
Реализует вызовы к:
- GNews API
- NewsAPI.org
- другие источники

#### `StatisticsService.java` / `StatisticsServiceImpl.java`
**Назначение**: Генерация аналитики
```java
Методы:
- getDailyStatistics(): StatisticsDto
- getWeeklyStatistics(): StatisticsDto
- getSentimentDistribution(): Map<String, Integer>
- getTrendAnalysis(): List<TrendDto>
```

---

### 9. `kafka/` - Apache Kafka интеграция

#### `kafka/producer/NewsProducer.java`
**Назначение**: Отправка событий о новых новостях
```java
Методы:
- sendNewsForAnalysis(NewsDto): void
- sendBatchNews(List<NewsDto>): void
```
Отправляет в топик: `new_news_item`

#### `kafka/consumer/SentimentAnalyzerConsumer.java`
**Назначение**: Потребление событий и запуск анализа
```java
@KafkaListener(topics = "new_news_item")
- consume(NewsDto): void
- Вызывает SentimentAnalyzer
- Сохраняет результат через SentimentService
```

#### `kafka/KafkaTopics.java`
**Назначение**: Константы для имен топиков
```java
public static final String NEW_NEWS = "new_news_item";
public static final String SENTIMENT_RESULT = "sentiment_result";
```

---

### 10. `scheduler/` - Планировщики задач

#### `NewsFetchScheduler.java`
**Назначение**: Автоматический сбор новостей
```java
@Scheduled(fixedDelay = 300000) // каждые 5 минут
- fetchAndProcessNews(): void
- Вызывает NewsApiService
- Фильтрует дубликаты
- Сохраняет через NewsService
- Отправляет в Kafka через Producer
```

---

### 11. `util/` - Утилитные классы

#### `SentimentAnalyzer.java`
**Назначение**: Анализ тональности текста (без ML)
```java
Методы:
- analyze(String text): SentimentResult
- calculateScore(String text): Double
Использует:
- Словари позитивных/негативных слов
- Подсчет эмоционально окрашенных слов
- Нормализация score от -1.0 до 1.0
```

#### `DateTimeUtil.java`
**Назначение**: Утилиты для работы с датами
```java
Методы:
- formatDateTime(LocalDateTime): String
- parseDateTime(String): LocalDateTime
- getStartOfDay(): LocalDateTime
- getEndOfDay(): LocalDateTime
```

---

## 🗄️ База данных

### Таблица `news`
```sql
CREATE TABLE news (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    content TEXT,
    source VARCHAR(100),
    url VARCHAR(1000) UNIQUE,
    published_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Таблица `sentiment`
```sql
CREATE TABLE sentiment (
    id BIGSERIAL PRIMARY KEY,
    news_id BIGINT UNIQUE REFERENCES news(id) ON DELETE CASCADE,
    sentiment_type VARCHAR(20) NOT NULL,
    score DOUBLE PRECISION,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Индексы
```sql
CREATE INDEX idx_news_published_at ON news(published_at DESC);
CREATE INDEX idx_news_source ON news(source);
CREATE INDEX idx_sentiment_type ON sentiment(sentiment_type);
CREATE INDEX idx_sentiment_analyzed_at ON sentiment(analyzed_at);
```

---

## 🔧 Технологии

- **Java 17** - язык программирования
- **Spring Boot 3** - основной фреймворк
- **Spring Web** - REST API
- **Spring Security** - безопасность
- **Spring Data JPA** - ORM
- **PostgreSQL** - реляционная БД
- **Apache Kafka** - очередь сообщений
- **MapStruct** - маппинг объектов
- **Liquibase** - миграции БД
- **Docker Compose** - оркестрация контейнеров
- **Swagger/OpenAPI** - документация API

---

## 🚀 Запуск проекта

### 1. Запуск инфраструктуры
```bash
docker-compose up -d
```

### 2. Запуск приложения
```bash
./mvnw spring-boot:run
```

### 3. Доступ к сервисам
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Kafka UI**: http://localhost:9000

---

## 📊 API Endpoints

### News
- `GET /api/news` - список всех новостей
- `GET /api/news/{id}` - конкретная новость
- `GET /api/news/search?keyword=bitcoin` - поиск
- `POST /api/news/fetch` - ручной запуск сбора

### Sentiment
- `GET /api/sentiment/{newsId}` - анализ новости
- `GET /api/sentiment/stats` - статистика

### Statistics
- `GET /api/statistics/daily` - дневная статистика
- `GET /api/statistics/weekly` - недельная статистика
- `GET /api/statistics/sentiment-distribution` - распределение

---

## 🔄 Workflow обработки новости

1. **Scheduler** каждые X минут вызывает `NewsApiService`
2. `NewsApiService` получает новости от внешних API
3. `NewsService` проверяет дубликаты и сохраняет в БД
4. `NewsProducer` отправляет событие в Kafka топик `new_news_item`
5. `SentimentAnalyzerConsumer` получает событие
6. `SentimentAnalyzer` анализирует тональность
7. `SentimentService` сохраняет результат в БД
8. UI получает обновленные данные через REST API

---

## 📈 Возможности расширения

1. **ML модели** - интеграция TensorFlow/PyTorch для точного анализа
2. **Кеширование** - Redis для популярных запросов
3. **Мониторинг** - Prometheus + Grafana
4. **Уведомления** - WebSocket для real-time обновлений
5. **Множество источников** - добавление новых News API
6. **Аналитика** - расширенные дашборды и отчеты

---

## 👨‍💻 Автор

Myrzabekov Farkhat

## 📄 Лицензия

MIT License