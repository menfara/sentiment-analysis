package myrzabekov.farkhat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Generic DTO для пагинированных ответов
 *
 * @param <T> тип элементов в списке
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagedResponse<T> {

  @JsonProperty("content")
  private List<T> content;

  @JsonProperty("page_number")
  private Integer pageNumber;

  @JsonProperty("page_size")
  private Integer pageSize;

  @JsonProperty("total_elements")
  private Long totalElements;

  @JsonProperty("total_pages")
  private Integer totalPages;

  @JsonProperty("is_first")
  private Boolean isFirst;

  @JsonProperty("is_last")
  private Boolean isLast;

  @JsonProperty("has_next")
  private Boolean hasNext;

  @JsonProperty("has_previous")
  private Boolean hasPrevious;

  /** Создает PagedResponse из Spring Page */
  public static <T> PagedResponse<T> of(org.springframework.data.domain.Page<T> page) {
    return PagedResponse.<T>builder()
        .content(page.getContent())
        .pageNumber(page.getNumber())
        .pageSize(page.getSize())
        .totalElements(page.getTotalElements())
        .totalPages(page.getTotalPages())
        .isFirst(page.isFirst())
        .isLast(page.isLast())
        .hasNext(page.hasNext())
        .hasPrevious(page.hasPrevious())
        .build();
  }

  @Override
  public String toString() {
    return String.format(
        "PagedResponse{page=%d/%d, size=%d, total=%d}",
        pageNumber, totalPages, pageSize, totalElements);
  }
}
