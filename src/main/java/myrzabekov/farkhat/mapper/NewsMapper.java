package myrzabekov.farkhat.mapper;

import myrzabekov.farkhat.dto.NewsCreateDto;
import myrzabekov.farkhat.dto.NewsDto;
import myrzabekov.farkhat.entity.News;
import org.mapstruct.*;

import java.util.List;

/** MapStruct маппер для преобразования News ↔ NewsDto */
@Mapper(
    componentModel = "spring",
    uses = {SentimentMapper.class},
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface NewsMapper {

  /**
   * Преобразует Entity в полный DTO (включая sentiment) sentiment маппится автоматически через
   * SentimentMapper
   */
  NewsDto toDto(News news);

  /**
   * Преобразует NewsCreateDto в Entity (для создания новости) ID и временные метки будут
   * установлены автоматически
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "sentiment", ignore = true)
  News toEntity(NewsCreateDto createDto);

  /** Преобразует полный DTO обратно в Entity Используется редко, в основном для тестов */
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  News toEntity(NewsDto dto);

  /** Преобразует список Entity в список DTO */
  List<NewsDto> toDtoList(List<News> newsList);

  /** Преобразует список NewsCreateDto в список Entity */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "sentiment", ignore = true)
  List<News> toEntityList(List<NewsCreateDto> createDtoList);

  /**
   * Обновляет существующую Entity из DTO Полезно для операций PATCH/PUT Игнорируем неизменяемые
   * поля
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "sentiment", ignore = true)
  void updateEntityFromDto(NewsDto dto, @MappingTarget News news);

  /** Частичное обновление из NewsCreateDto */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "sentiment", ignore = true)
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  void updateEntityFromCreateDto(NewsCreateDto createDto, @MappingTarget News news);
}
