package myrzabekov.farkhat.util.impl;

import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.util.SentimentAnalyzer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Анализатор тональности на основе словарей (Bag-of-Words) Быстрый, не требует ML библиотек,
 * работает без интернета
 */
@Slf4j
@Component
@ConditionalOnProperty(
    name = "sentiment.analyzer.type",
    havingValue = "dictionary",
    matchIfMissing = true)
public class DictionaryBasedSentimentAnalyzer implements SentimentAnalyzer {

  private static final Set<String> POSITIVE_WORDS =
      new HashSet<>(
          Arrays.asList(
              // Русские позитивные слова
              "отлично",
              "прекрасно",
              "великолепно",
              "замечательно",
              "превосходно",
              "восхитительно",
              "хорошо",
              "хороший",
              "хорошая",
              "хорошее",
              "успех",
              "успешный",
              "достижение",
              "рост",
              "увеличение",
              "прибыль",
              "победа",
              "выигрыш",
              "радость",
              "счастье",
              "улучшение",
              "прогресс",
              "развитие",
              "инновация",
              "прорыв",
              "эффективность",
              "качество",
              "надежность",
              "стабильность",
              "безопасность",
              "уверенность",
              "оптимизм",
              "позитивный",
              "положительный",
              "благоприятный",
              "перспективный",
              "впечатляющий",
              "потрясающий",
              "фантастический",
              "невероятный",
              "удивительный",
              "выгодный",
              "полезный",
              "ценный",
              "важный",
              "значимый",
              "лидер",
              "лидирующий",
              "рекорд",
              "рекордный",
              "максимальный",
              "высокий",
              "сильный",
              "мощный",
              "быстрый",
              "эффективный",
              "продуктивный",
              "инновационный",
              "революционный",

              // English positive words
              "excellent",
              "great",
              "good",
              "amazing",
              "wonderful",
              "fantastic",
              "superb",
              "outstanding",
              "brilliant",
              "success",
              "successful",
              "achievement",
              "growth",
              "increase",
              "profit",
              "gain",
              "win",
              "victory",
              "joy",
              "happiness",
              "positive",
              "improvement",
              "progress",
              "innovation",
              "breakthrough",
              "efficient",
              "quality",
              "reliable",
              "stable",
              "secure",
              "confident",
              "optimistic",
              "favorable",
              "impressive",
              "awesome",
              "incredible",
              "remarkable",
              "valuable",
              "beneficial",
              "leader",
              "leading",
              "record",
              "high",
              "strong",
              "powerful",
              "fast",
              "productive"));

  private static final Set<String> NEGATIVE_WORDS =
      new HashSet<>(
          Arrays.asList(
              // Русские негативные слова
              "плохо",
              "плохой",
              "плохая",
              "плохое",
              "ужасно",
              "ужасный",
              "кошмар",
              "катастрофа",
              "провал",
              "неудача",
              "убыток",
              "потеря",
              "снижение",
              "падение",
              "спад",
              "кризис",
              "проблема",
              "проблемный",
              "опасность",
              "опасный",
              "угроза",
              "риск",
              "рисковый",
              "слабый",
              "низкий",
              "недостаток",
              "дефицит",
              "нехватка",
              "отсутствие",
              "негативный",
              "отрицательный",
              "неблагоприятный",
              "неудачный",
              "безуспешный",
              "разрушение",
              "уничтожение",
              "крах",
              "банкротство",
              "дефолт",
              "долг",
              "задолженность",
              "авария",
              "инцидент",
              "происшествие",
              "жертва",
              "пострадавший",
              "ущерб",
              "вред",
              "насилие",
              "конфликт",
              "война",
              "атака",
              "террор",
              "преступление",
              "коррупция",
              "мошенничество",
              "обман",
              "скандал",
              "критика",
              "осуждение",
              "штраф",
              "санкции",
              "запрет",
              "ограничение",
              "сокращение",
              "увольнение",
              "закрытие",
              "остановка",
              "задержка",
              "отмена",
              "отказ",
              "отклонение",
              "нарушение",
              "ошибка",
              "сбой",

              // English negative words
              "bad",
              "terrible",
              "awful",
              "horrible",
              "disaster",
              "catastrophe",
              "failure",
              "loss",
              "decline",
              "fall",
              "drop",
              "crisis",
              "problem",
              "danger",
              "dangerous",
              "threat",
              "risk",
              "risky",
              "weak",
              "low",
              "negative",
              "unfavorable",
              "harmful",
              "destruction",
              "collapse",
              "bankruptcy",
              "default",
              "debt",
              "accident",
              "incident",
              "victim",
              "damage",
              "violence",
              "conflict",
              "war",
              "attack",
              "terror",
              "crime",
              "corruption",
              "fraud",
              "scandal",
              "criticism",
              "penalty",
              "sanction",
              "ban",
              "restriction",
              "reduction",
              "layoff",
              "closure",
              "delay",
              "cancellation",
              "error"));

  private static final Set<String> INTENSIFIERS =
      new HashSet<>(
          Arrays.asList(
              "очень",
              "весьма",
              "крайне",
              "чрезвычайно",
              "исключительно",
              "невероятно",
              "extremely",
              "very",
              "highly",
              "incredibly",
              "exceptionally",
              "remarkably"));

  private static final Set<String> NEGATIONS =
      new HashSet<>(
          Arrays.asList(
              "не", "нет", "ни", "никакой", "без", "never", "no", "not", "neither", "without"));

  private static final Pattern WORD_PATTERN = Pattern.compile("\\b\\w+\\b");

  @Override
  public SentimentResult analyze(String text) {
    if (text == null || text.trim().isEmpty()) {
      log.warn("Empty text provided for sentiment analysis");
      return new SentimentResult(0.0, SentimentType.NEUTRAL, 0, 0, 0);
    }

    String normalizedText = text.toLowerCase();
    List<String> words = extractWords(normalizedText);

    if (words.isEmpty()) {
      return new SentimentResult(0.0, SentimentType.NEUTRAL, 0, 0, 0);
    }

    SentimentCounts counts = countSentimentWords(words);
    double score = calculateScore(counts, words.size());
    SentimentType type = SentimentType.fromScore(score);

    log.debug(
        "Dictionary analyzer: score={}, type={}, pos={}, neg={}",
        score,
        type,
        counts.positive,
        counts.negative);

    return new SentimentResult(score, type, counts.positive, counts.negative, words.size());
  }

  @Override
  public boolean hasEmotionalContent(String text) {
    if (text == null || text.trim().isEmpty()) {
      return false;
    }

    String normalized = text.toLowerCase();
    return POSITIVE_WORDS.stream().anyMatch(normalized::contains)
        || NEGATIVE_WORDS.stream().anyMatch(normalized::contains);
  }

  @Override
  public String getAnalyzerInfo() {
    return "Dictionary-Based Analyzer v1.0 (Bag-of-Words)";
  }

  @Override
  public Map<String, Integer> getStatistics() {
    Map<String, Integer> stats = new HashMap<>();
    stats.put("positive_words", POSITIVE_WORDS.size());
    stats.put("negative_words", NEGATIVE_WORDS.size());
    stats.put("intensifiers", INTENSIFIERS.size());
    stats.put("negations", NEGATIONS.size());
    return stats;
  }

  private List<String> extractWords(String text) {
    return WORD_PATTERN
        .matcher(text)
        .results()
        .map(m -> m.group().toLowerCase())
        .collect(Collectors.toList());
  }

  private SentimentCounts countSentimentWords(List<String> words) {
    int positiveCount = 0;
    int negativeCount = 0;

    for (int i = 0; i < words.size(); i++) {
      String word = words.get(i);
      boolean isPositive = POSITIVE_WORDS.contains(word);
      boolean isNegative = NEGATIVE_WORDS.contains(word);

      if (!isPositive && !isNegative) {
        continue;
      }

      SentimentContext context = analyzeContext(words, i);
      int score = (int) context.multiplier;

      boolean addToPositive = isPositive ^ context.isNegated;

      if (addToPositive) {
        positiveCount += score;
      } else {
        negativeCount += score;
      }
    }

    return new SentimentCounts(positiveCount, negativeCount);
  }

  private SentimentContext analyzeContext(List<String> words, int currentIndex) {
    double multiplier = 1.0;
    boolean isNegated = false;
    int start = Math.max(0, currentIndex - 3);

    for (int j = start; j < currentIndex; j++) {
      String prevWord = words.get(j);
      if (INTENSIFIERS.contains(prevWord)) {
        multiplier *= 1.5;
      }
      if (NEGATIONS.contains(prevWord)) {
        isNegated = !isNegated;
      }
    }
    return new SentimentContext(multiplier, isNegated);
  }

  private double calculateScore(SentimentCounts counts, int totalWords) {
    int totalSentimentWords = counts.positive + counts.negative;

    if (totalSentimentWords == 0) {
      return 0.0;
    }

    double rawScore = (double) (counts.positive - counts.negative) / totalSentimentWords;
    double density = (double) totalSentimentWords / totalWords;
    double densityMultiplier = Math.min(1.0, density * 3.0);
    double finalScore = rawScore * densityMultiplier;

    return Math.max(-1.0, Math.min(1.0, finalScore));
  }

  private record SentimentContext(double multiplier, boolean isNegated) {}
  private record SentimentCounts(int positive, int negative) {}
}
