package myrzabekov.farkhat.service;

import myrzabekov.farkhat.dto.NewsCreateDto;
import myrzabekov.farkhat.dto.NewsDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/** Сервис для управления новостями */
public interface NewsService {

  /**
   * Создает новую новость
   *
   * @param createDto данные для создания
   * @return созданная новость
   */
  NewsDto createNews(NewsCreateDto createDto);

  /**
   * Сохраняет новость (create или update)
   *
   * @param createDto данные новости
   * @return сохраненная новость
   */
  NewsDto saveNews(NewsCreateDto createDto);

  /**
   * Получает новость по ID
   *
   * @param id идентификатор новости
   * @return новость
   * @throws myrzabekov.farkhat.exception.NewsNotFoundException если не найдена
   */
  NewsDto getNewsById(Long id);

  /**
   * Получает все новости с пагинацией
   *
   * @param pageable параметры пагинации
   * @return страница новостей
   */
  Page<NewsDto> getAllNews(Pageable pageable);

  /**
   * Получает все новости без пагинации
   *
   * @return список всех новостей
   */
  List<NewsDto> getAllNews();

  /**
   * Поиск новостей по ключевому слову в заголовке
   *
   * @param keyword ключевое слово
   * @return список найденных новостей
   */
  List<NewsDto> searchNewsByTitle(String keyword);

  /**
   * Получает новости по источнику
   *
   * @param source название источника
   * @return список новостей
   */
  List<NewsDto> getNewsBySource(String source);

  /**
   * Получает новости, опубликованные в заданном диапазоне дат
   *
   * @param startDate начальная дата
   * @param endDate конечная дата
   * @return список новостей
   */
  List<NewsDto> getNewsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

  /**
   * Получает последние N новостей
   *
   * @param limit количество новостей
   * @return список последних новостей
   */
  List<NewsDto> getLatestNews(int limit);

  /**
   * Получает новости без анализа тональности
   *
   * @return список новостей без sentiment
   */
  List<NewsDto> getNewsWithoutSentiment();

  /**
   * Обновляет новость
   *
   * @param id идентификатор новости
   * @param updateDto данные для обновления
   * @return обновленная новость
   */
  NewsDto updateNews(Long id, NewsCreateDto updateDto);

  /**
   * Удаляет новость по ID
   *
   * @param id идентификатор новости
   */
  void deleteNews(Long id);

  /**
   * Удаляет старые новости (опубликованные до указанной даты)
   *
   * @param beforeDate дата отсечения
   * @return количество удаленных новостей
   */
  long deleteOldNews(LocalDateTime beforeDate);

  /**
   * Проверяет существование новости по URL (для избежания дубликатов)
   *
   * @param url URL новости
   * @return true если новость существует
   */
  boolean existsByUrl(String url);

  /**
   * Подсчитывает общее количество новостей
   *
   * @return количество новостей
   */
  long countAllNews();

  /**
   * Подсчитывает новости по источнику
   *
   * @param source название источника
   * @return количество новостей
   */
  long countBySource(String source);
}
