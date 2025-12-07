# 🗺️ Roadmap разработки News Sentiment Analysis System

## Общий принцип разработки: **Bottom-Up подход**
Начинаем с фундамента (модели данных) и двигаемся вверх к API и интеграциям.

---

## 📋 Этап 0: Подготовка инфраструктуры (30 минут)

### 0.1 Настройка зависимостей
- [ ] `pom.xml` - добавить все необходимые зависимости
    - Spring Boot Starter Web
    - Spring Boot Starter Data JPA
    - Spring Boot Starter Security
    - Spring Kafka
    - PostgreSQL Driver
    - Liquibase
    - MapStruct
    - Lombok
    - Validation API
    - SpringDoc OpenAPI

### 0.2 Конфигурационные файлы
- [ ] `application.yml` - основные настройки
- [ ] `application-dev.yml` - dev профиль
- [ ] `docker-compose.yml` - PostgreSQL + Kafka + Zookeeper

### 0.3 Запуск инфраструктуры
```bash
docker-compose up -d
```

---

## 📦 Этап 1: Модель данных (1-2 часа)

### Порядок разработки:

#### 1.1 Enums и константы
- [ ] **`entity/SentimentType.java`** ⭐ **НАЧАТЬ ЗДЕСЬ**
    - Enum: POSITIVE, NEGATIVE, NEUTRAL
    - Самый простой класс, основа для других

#### 1.2 JPA Entities
- [ ] **`entity/News.java`** ⭐⭐
    - Основная сущность
    - Аннотации JPA (@Entity, @Table, @Id)
    - Связи (@OneToOne)
    - Временные метки (createdAt, updatedAt)

- [ ] **`entity/Sentiment.java`** ⭐⭐
    - Зависит от News и SentimentType
    - Связь с News через @OneToOne

#### 1.3 Liquibase миграции
- [ ] **`db/changelog/db.changelog-master.xml`**
    - Главный файл миграций

- [ ] **`db/changelog/01-create-news-table.xml`**
    - CREATE TABLE news
    - Индексы

- [ ] **`db/changelog/02-create-sentiment-table.xml`**
    - CREATE TABLE sentiment
    - Foreign Key на news
    - Индексы

### ✅ Checkpoint 1: Запустить приложение и проверить создание таблиц в БД

---

## 🗄️ Этап 2: Репозитории (30 минут)

### Порядок разработки:

- [ ] **`repository/NewsRepository.java`** ⭐⭐
    - extends JpaRepository<News, Long>
    - Кастомные методы поиска
    - Query methods (findBy...)

- [ ] **`repository/SentimentRepository.java`** ⭐⭐
    - extends JpaRepository<Sentiment, Long>
    - Методы для статистики

### ✅ Checkpoint 2: Написать простые тесты репозиториев

---

## 📝 Этап 3: DTOs (1 час)

### Порядок разработки:

#### 3.1 Базовые DTOs
- [ ] **`dto/NewsCreateDto.java`** ⭐
    - Для создания новости (от API)
    - Validation аннотации (@NotNull, @NotBlank)

- [ ] **`dto/NewsDto.java`** ⭐⭐
    - Полное представление для клиента
    - Включает SentimentDto

- [ ] **`dto/SentimentDto.java`** ⭐
    - Простой DTO для тональности

#### 3.2 Вспомогательные DTOs
- [ ] **`dto/StatisticsDto.java`** ⭐
    - Для дашборда

- [ ] **`dto/ErrorResponse.java`** ⭐
    - Стандартизация ошибок

---

## 🔄 Этап 4: Mappers (30 минут)

### Порядок разработки:

- [ ] **`mapper/NewsMapper.java`** ⭐⭐
    - @Mapper(componentModel = "spring")
    - Entity ↔ DTO преобразования

- [ ] **`mapper/SentimentMapper.java`** ⭐
    - Простой маппер

### ✅ Checkpoint 3: Запустить приложение, проверить генерацию MapStruct классов

---

## 🛠️ Этап 5: Утилиты (1 час)

### Порядок разработки:

- [ ] **`util/DateTimeUtil.java`** ⭐
    - Вспомогательные методы для дат
    - Форматирование, парсинг

- [ ] **`util/SentimentAnalyzer.java`** ⭐⭐⭐ **ВАЖНО**
    - Логика анализа тональности
    - Словари позитивных/негативных слов
    - Подсчет score (-1.0 до 1.0)
    - Определение типа (POSITIVE/NEGATIVE/NEUTRAL)

---

## 🎯 Этап 6: Бизнес-логика - Services (3-4 часа)

### Порядок разработки:

#### 6.1 Базовые сервисы (интерфейсы)
- [ ] **`service/NewsService.java`** ⭐
    - Контракт для работы с новостями

- [ ] **`service/SentimentService.java`** ⭐
    - Контракт для анализа

- [ ] **`service/NewsApiService.java`** ⭐
    - Контракт для внешних API

- [ ] **`service/StatisticsService.java`** ⭐
    - Контракт для статистики

#### 6.2 Реализации (от простого к сложному)

- [ ] **`service/impl/SentimentServiceImpl.java`** ⭐⭐
    - Использует SentimentRepository
    - Использует SentimentAnalyzer
    - Сохранение результатов

- [ ] **`service/impl/NewsServiceImpl.java`** ⭐⭐⭐
    - CRUD операции
    - Проверка дубликатов (по URL)
    - Пагинация
    - Поиск

- [ ] **`service/impl/StatisticsServiceImpl.java`** ⭐⭐
    - Агрегация данных
    - Подсчет статистики

- [ ] **`service/impl/NewsApiServiceImpl.java`** ⭐⭐⭐
    - HTTP клиент (RestTemplate или WebClient)
    - Интеграция с GNews API
    - Обработка ответов
    - Error handling

### ✅ Checkpoint 4: Unit тесты для сервисов

---

## ⚠️ Этап 7: Exception Handling (1 час)

### Порядок разработки:

- [ ] **`exception/NewsNotFoundException.java`** ⭐
    - Кастомное исключение

- [ ] **`exception/ExternalApiException.java`** ⭐
    - Для ошибок внешних API

- [ ] **`exception/GlobalExceptionHandler.java`** ⭐⭐
    - @RestControllerAdvice
    - @ExceptionHandler методы
    - Форматирование ErrorResponse

---

## 🌐 Этап 8: REST Controllers (2 часа)

### Порядок разработки:

- [ ] **`controller/NewsController.java`** ⭐⭐⭐
    - GET /api/news (список с пагинацией)
    - GET /api/news/{id}
    - GET /api/news/search
    - POST /api/news/fetch
    - Validation
    - Response Entity

- [ ] **`controller/SentimentController.java`** ⭐⭐
    - GET /api/sentiment/{newsId}
    - GET /api/sentiment/stats

- [ ] **`controller/StatisticsController.java`** ⭐⭐
    - GET /api/statistics/daily
    - GET /api/statistics/weekly
    - GET /api/statistics/sentiment-distribution

### ✅ Checkpoint 5: Протестировать через Postman/Swagger

---

## 📨 Этап 9: Kafka интеграция (2-3 часа)

### Порядок разработки:

#### 9.1 Конфигурация
- [ ] **`config/KafkaConfig.java`** ⭐⭐⭐
    - Producer Factory
    - Consumer Factory
    - Kafka Template
    - Serializers/Deserializers

#### 9.2 Топики
- [ ] **`kafka/KafkaTopics.java`** ⭐
    - Константы для имен топиков

#### 9.3 Producer
- [ ] **`kafka/producer/NewsProducer.java`** ⭐⭐
    - send() метод
    - Логирование
    - Error handling

#### 9.4 Consumer
- [ ] **`kafka/consumer/SentimentAnalyzerConsumer.java`** ⭐⭐⭐ **КРИТИЧНО**
    - @KafkaListener
    - Десериализация NewsDto
    - Вызов SentimentAnalyzer
    - Сохранение через SentimentService
    - Error handling и retry логика

### ✅ Checkpoint 6:
- Отправить тестовое сообщение через Producer
- Проверить обработку Consumer'ом
- Проверить сохранение в БД

---

## ⏰ Этап 10: Scheduler (1 час)

### Порядок разработки:

- [ ] **`config/SchedulerConfig.java`** ⭐
    - @EnableScheduling
    - Thread pool настройка

- [ ] **`scheduler/NewsFetchScheduler.java`** ⭐⭐⭐
    - @Scheduled(fixedDelay = 300000) // 5 минут
    - Вызов NewsApiService
    - Фильтрация дубликатов
    - Сохранение через NewsService
    - Отправка в Kafka через NewsProducer
    - Логирование

### ✅ Checkpoint 7: Запустить и наблюдать автоматический сбор новостей

---

## 🔒 Этап 11: Security & CORS (1 час)

### Порядок разработки:

- [ ] **`config/CorsConfig.java`** ⭐
    - Разрешенные origins
    - Методы и заголовки

- [ ] **`config/SecurityConfig.java`** ⭐⭐
    - Публичные endpoints
    - CSRF настройка
    - Базовая авторизация (опционально)

---

## 📚 Этап 12: Документация API (30 минут)

### Порядок разработки:

- [ ] **`config/OpenApiConfig.java`** ⭐
    - Swagger/OpenAPI настройка
    - Метаданные API

- [ ] Добавить аннотации в контроллеры:
    - @Tag
    - @Operation
    - @ApiResponse

### ✅ Checkpoint 8: Проверить Swagger UI на http://localhost:8080/swagger-ui.html

---

## 🧪 Этап 13: Тестирование (2-3 часа)

### Порядок тестирования:

#### 13.1 Unit тесты
- [ ] Service слой тесты (Mockito)
- [ ] Util классы тесты
- [ ] Mapper тесты

#### 13.2 Integration тесты
- [ ] Repository тесты (@DataJpaTest)
- [ ] Controller тесты (@WebMvcTest)
- [ ] Kafka тесты (@EmbeddedKafka)

#### 13.3 E2E тесты
- [ ] Полный флоу: API → Scheduler → Kafka → Analyzer → DB
- [ ] Тестирование через REST API

---

## 🎨 Этап 14: Frontend (опционально, 4-6 часов)

### React Dashboard:

- [ ] Компонент списка новостей
- [ ] Карточки новостей с тональностью
- [ ] График распределения sentiment
- [ ] Дневная/недельная статистика
- [ ] Real-time обновления (polling)
- [ ] Поиск по ключевым словам

---

## 🐳 Этап 15: Docker & Deployment (1-2 часа)

### Порядок разработки:

- [ ] **`Dockerfile`** для Spring Boot приложения
- [ ] **`docker-compose.yml`** полная версия:
    - PostgreSQL
    - Kafka
    - Zookeeper
    - Spring Boot App
- [ ] `.env` файл для переменных окружения
- [ ] Тестирование полной сборки

---

## 📊 Этап 16: Мониторинг (опционально, 2 часа)

- [ ] Spring Actuator endpoints
- [ ] Логирование (Logback конфигурация)
- [ ] Health checks
- [ ] Metrics

---

## 🎯 Приоритетная последовательность (TL;DR)

### Фаза 1: Минимальный MVP (8-10 часов)
1. ✅ Entities + Liquibase
2. ✅ Repositories
3. ✅ DTOs + Mappers
4. ✅ SentimentAnalyzer (util)
5. ✅ Services (базовые CRUD)
6. ✅ Controllers (минимум)
7. ✅ Exception Handling

**Результат**: Работающий REST API для новостей

### Фаза 2: Интеграции (6-8 часов)
8. ✅ NewsApiService (внешние API)
9. ✅ Kafka Producer + Consumer
10. ✅ Scheduler

**Результат**: Автоматический сбор и анализ новостей

### Фаза 3: Полировка (4-6 часов)
11. ✅ Security + CORS
12. ✅ OpenAPI документация
13. ✅ Тестирование
14. ✅ Docker + Deployment

**Результат**: Production-ready приложение

---

## 💡 Советы по разработке

### ✅ DO (Делать):
- Коммитить после каждого Checkpoint
- Писать тесты параллельно с кодом
- Использовать Lombok для сокращения boilerplate
- Логировать важные события (особенно в Kafka)
- Добавлять TODO комментарии для будущих улучшений

### ❌ DON'T (Не делать):
- Не пытаться сделать всё идеально с первого раза
- Не переходить к следующему этапу без тестирования текущего
- Не игнорировать exception handling
- Не хардкодить конфигурацию (использовать application.yml)
- Не забывать про транзакции в сервисах (@Transactional)

---

## 🚀 Быстрый старт для нетерпеливых

Если хочешь увидеть результат быстро, делай в таком порядке:

1. **День 1 (4 часа)**: Этапы 1-4 → Базовый REST API
2. **День 2 (4 часа)**: Этапы 5-8 → Полноценный API с логикой
3. **День 3 (4 часа)**: Этапы 9-10 → Kafka + автоматизация
4. **День 4 (2 часа)**: Этапы 11-12 → Документация и security

**Итого**: 14 часов = работающая система! 🎉

---

## 📈 Метрики прогресса

- [ ] 0% - Проект создан
- [ ] 20% - Entities + Repositories готовы
- [ ] 40% - Services + Controllers работают
- [ ] 60% - Kafka интегрирована
- [ ] 80% - Scheduler запущен, система работает E2E
- [ ] 90% - Тесты написаны
- [ ] 100% - Production ready + документация

---

## 🎓 Чему научишься

- ✅ Многослойная архитектура Spring Boot
- ✅ JPA и работа с БД
- ✅ Kafka Producer/Consumer паттерны
- ✅ Scheduled tasks
- ✅ REST API best practices
- ✅ MapStruct для DTO mapping
- ✅ Exception handling стратегии
- ✅ Интеграция с внешними API
- ✅ Docker containerization

---
