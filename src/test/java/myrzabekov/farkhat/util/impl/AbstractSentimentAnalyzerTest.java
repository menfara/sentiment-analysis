package myrzabekov.farkhat.util.impl;

import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.util.SentimentAnalyzer;
import myrzabekov.farkhat.util.SentimentAnalyzer.SentimentResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Base test class that defines the contract for ANY SentimentAnalyzer implementation. It doesn't
 * know about libraries, files, or specific mocks.
 */
public abstract class AbstractSentimentAnalyzerTest {

  // The System Under Test
  protected abstract SentimentAnalyzer getAnalyzer();

  // Abstract methods to configure the specific "Backend" (Stanford, Dictionary, GPT, etc.)
  protected abstract void mockPositiveSentiment(String text);

  protected abstract void mockNegativeSentiment(String text);

  protected abstract void mockNeutralSentiment(String text);

  // --- COMMON TESTS ---

  @Test
  @DisplayName("Analyze: Should return NEUTRAL (0.0) when text is null")
  void analyze_NullText_ReturnsNeutral() {
    SentimentResult result = getAnalyzer().analyze(null);
    assertNotNull(result);
    assertEquals(0.0, result.score());
    assertEquals(SentimentType.NEUTRAL, result.type());
  }

  @Test
  @DisplayName("Analyze: Should return NEUTRAL (0.0) when text is empty")
  void analyze_EmptyText_ReturnsNeutral() {
    SentimentResult result = getAnalyzer().analyze("   ");
    assertEquals(0.0, result.score());
  }

  @Test
  @DisplayName("Analyze: Should calculate POSITIVE score")
  void analyze_PositiveText_CalculatesCorrectly() {
    String text = "This is a great day.";
    mockPositiveSentiment(text); // Let the subclass handle HOW to make it positive

    SentimentResult result = getAnalyzer().analyze(text);

    assertTrue(result.score() > 0, "Score should be positive");
    assertEquals(SentimentType.POSITIVE, result.type());
    assertEquals(1, result.positiveCount());
  }

  @Test
  @DisplayName("Analyze: Should calculate NEGATIVE score")
  void analyze_NegativeText_CalculatesCorrectly() {
    String text = "Bad error.";
    mockNegativeSentiment(text); // Let the subclass handle HOW to make it negative

    SentimentResult result = getAnalyzer().analyze(text);

    assertTrue(result.score() < 0, "Score should be negative");
    assertEquals(1, result.negativeCount());
  }

  @Test
  @DisplayName("HasEmotionalContent: Should detect strong emotion")
  void hasEmotionalContent_StrongSentiment_ReturnsTrue() {
    String text = "Love";
    mockPositiveSentiment(text); // Assuming "Positive" is emotional enough

    boolean hasEmotion = getAnalyzer().hasEmotionalContent(text);
    assertTrue(hasEmotion);
  }

  @Test
  @DisplayName("Info: Should return analyzer name")
  void getAnalyzerInfo_ReturnsString() {
    assertNotNull(getAnalyzer().getAnalyzerInfo());
  }
}
