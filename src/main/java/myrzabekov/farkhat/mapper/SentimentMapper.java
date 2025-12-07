package myrzabekov.farkhat.mapper;

import myrzabekov.farkhat.dto.SentimentDto;
import myrzabekov.farkhat.entity.Sentiment;
import org.mapstruct.*;

import java.util.List;

/** MapStruct маппер для преобразования Sentiment ↔ SentimentDto */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SentimentMapper {

  /** Преобразует Entity в DTO Маппинг news.id → newsId для избежания циклических зависимостей */
  @Mapping(source = "news.id", target = "newsId")
  SentimentDto toDto(Sentiment sentiment);

  /** Преобразует DTO в Entity newsId не маппится напрямую, так как это часть связи OneToOne */
  @Mapping(target = "news", ignore = true)
  @Mapping(target = "id", ignore = true) // ID устанавливается БД
  Sentiment toEntity(SentimentDto dto);

  /** Преобразует список Entity в список DTO */
  List<SentimentDto> toDtoList(List<Sentiment> sentiments);

  /** Обновляет существующую Entity из DTO Игнорируя id и news */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "news", ignore = true)
  @Mapping(target = "analyzedAt", ignore = true)
  void updateEntityFromDto(SentimentDto dto, @MappingTarget Sentiment sentiment);
}
