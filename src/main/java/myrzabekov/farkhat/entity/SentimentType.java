package myrzabekov.farkhat.entity;

import lombok.Getter;

@Getter
public enum SentimentType {
  POSITIVE("Позитивная"),
  NEGATIVE("Негативная"),
  NEUTRAL("Нейтральная");

  private final String displayName;

  SentimentType(String displayName) {
    this.displayName = displayName;
  }

  public static SentimentType fromScore(double score) {
    if (score > 0.1) {
      return POSITIVE;
    } else if (score < -0.1) {
      return NEGATIVE;
    } else {
      return NEUTRAL;
    }
  }
}
