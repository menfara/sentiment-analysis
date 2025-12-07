package myrzabekov.farkhat.util;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Утилитный класс для работы с датами и временем */
public final class DateTimeUtil {

  private static final String UNKNOWN = "Неизвестно";

  private DateTimeUtil() {
    throw new IllegalStateException("Utility class");
  }

  // Форматтеры для различных форматов
  private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
  private static final DateTimeFormatter DISPLAY_FORMATTER =
      DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.forLanguageTag("ru"));
  private static final DateTimeFormatter DATE_ONLY_FORMATTER =
      DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("ru"));
  private static final DateTimeFormatter TIME_ONLY_FORMATTER =
      DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("ru"));

  /**
   * Форматирует дату и время для отображения пользователю
   *
   * @param dateTime дата и время
   * @return отформатированная строка (например, "07.12.2024 15:30")
   */
  public static String formatForDisplay(LocalDateTime dateTime) {
    if (dateTime == null) return UNKNOWN;
    return dateTime.format(DISPLAY_FORMATTER);
  }

  /**
   * Форматирует только дату
   *
   * @param dateTime дата и время
   * @return отформатированная строка (например, "07.12.2024")
   */
  public static String formatDateOnly(LocalDateTime dateTime) {
    if (dateTime == null) return UNKNOWN;
    return dateTime.format(DATE_ONLY_FORMATTER);
  }

  /**
   * Форматирует только время
   *
   * @param dateTime дата и время
   * @return отформатированная строка (например, "15:30")
   */
  public static String formatTimeOnly(LocalDateTime dateTime) {
    if (dateTime == null) return UNKNOWN;
    return dateTime.format(TIME_ONLY_FORMATTER);
  }

  /**
   * Парсит строку в ISO формате в LocalDateTime
   *
   * @param isoString строка в ISO формате
   * @return LocalDateTime или null если парсинг не удался
   */
  public static LocalDateTime parseIsoDateTime(String isoString) {
    if (isoString == null || isoString.trim().isEmpty()) {
      return null;
    }
    try {
      return LocalDateTime.parse(isoString, ISO_FORMATTER);
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  /**
   * Получает начало дня для указанной даты (00:00:00)
   *
   * @param dateTime исходная дата
   * @return начало дня
   */
  public static LocalDateTime getStartOfDay(LocalDateTime dateTime) {
    if (dateTime == null) return null;
    return dateTime.toLocalDate().atStartOfDay();
  }

  /** Получает начало текущего дня */
  public static LocalDateTime getStartOfToday() {
    return LocalDateTime.now().toLocalDate().atStartOfDay();
  }

  /**
   * Получает конец дня для указанной даты (23:59:59.999999999)
   *
   * @param dateTime исходная дата
   * @return конец дня
   */
  public static LocalDateTime getEndOfDay(LocalDateTime dateTime) {
    if (dateTime == null) return null;
    return dateTime.toLocalDate().atTime(23, 59, 59, 999_999_999);
  }

  /** Получает конец текущего дня */
  public static LocalDateTime getEndOfToday() {
    return LocalDateTime.now().toLocalDate().atTime(23, 59, 59, 999_999_999);
  }

  /**
   * Форматирует время как "X минут/часов/дней назад"
   *
   * @param dateTime дата и время в прошлом
   * @return строка вида "5 мин. назад", "3 ч. назад", "2 дн. назад"
   */
  public static String getTimeAgo(LocalDateTime dateTime) {
    if (dateTime == null) {
      return UNKNOWN;
    }

    LocalDateTime now = LocalDateTime.now();
    Duration duration = Duration.between(dateTime, now);

    long seconds = duration.getSeconds();

    if (seconds < 0) {
      return "в будущем";
    } else if (seconds < 60) {
      return "только что";
    } else if (seconds < 3600) {
      long minutes = seconds / 60;
      return minutes + " мин. назад";
    } else if (seconds < 86400) {
      long hours = seconds / 3600;
      return hours + " ч. назад";
    } else if (seconds < 2592000) { // 30 дней
      long days = seconds / 86400;
      return days + " дн. назад";
    } else {
      return formatDateOnly(dateTime);
    }
  }

  /** Проверяет, произошло ли событие сегодня */
  public static boolean isToday(LocalDateTime dateTime) {
    if (dateTime == null) return false;
    LocalDateTime now = LocalDateTime.now();
    return dateTime.toLocalDate().equals(now.toLocalDate());
  }

  /** Проверяет, произошло ли событие на этой неделе */
  public static boolean isThisWeek(LocalDateTime dateTime) {
    if (dateTime == null) return false;
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime weekStart =
        now.minusDays(now.getDayOfWeek().getValue() - 1L).toLocalDate().atStartOfDay();
    return dateTime.isAfter(weekStart);
  }

  /** Получает дату N дней назад */
  public static LocalDateTime getDaysAgo(int days) {
    return LocalDateTime.now().minusDays(days);
  }

  /** Получает дату N часов назад */
  public static LocalDateTime getHoursAgo(int hours) {
    return LocalDateTime.now().minusHours(hours);
  }

  /** Конвертирует LocalDateTime в UTC */
  public static LocalDateTime toUtc(LocalDateTime localDateTime) {
    if (localDateTime == null) return null;
    return localDateTime
        .atZone(ZoneId.systemDefault())
        .withZoneSameInstant(ZoneId.of("UTC"))
        .toLocalDateTime();
  }

  /** Конвертирует UTC в локальное время */
  public static LocalDateTime fromUtc(LocalDateTime utcDateTime) {
    if (utcDateTime == null) return null;
    return utcDateTime
        .atZone(ZoneId.of("UTC"))
        .withZoneSameInstant(ZoneId.systemDefault())
        .toLocalDateTime();
  }
}
