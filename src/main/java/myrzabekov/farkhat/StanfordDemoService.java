package myrzabekov.farkhat;

import myrzabekov.farkhat.util.SentimentAnalyzer.SentimentResult;
import myrzabekov.farkhat.util.impl.StanfordNLPSentimentAnalyzer;

import java.util.HashMap;
import java.util.Map;

public class StanfordDemoService {

  public static void main(String[] args) {
    System.out.println("⏳ Starting application...");

    // 1. Instantiate the analyzer manually (No Spring DI)
    StanfordNLPSentimentAnalyzer analyzer = new StanfordNLPSentimentAnalyzer();

    // 2. IMPORTANT: Manually call init() to load the heavy NLP models
    // In Spring, @PostConstruct does this automatically. Here, we do it explicitly.
    System.out.println("⏳ Loading Stanford CoreNLP models (this may take a few seconds)...");
    analyzer.init();
    System.out.println("✅ Models loaded!");

    // 3. Prepare Test Data (Map)
    Map<String, String> testCases = new HashMap<>();
    testCases.put("Negative", "This product is terrible and I hate it.");
    testCases.put("Positive", "I absolutely love this amazing place!");
    testCases.put("Neutral", "The package was delivered on Tuesday.");
    testCases.put("Mixed", "The food was good, but the service was slow.");
    testCases.put("Complex", "It wasn't as bad as I expected, actually it was quite decent.");
    // --- Mixed & Contrast (The "But" factor) ---
    testCases.put(
        "Mixed_Contrast_1",
        "The plot was engaging, although the pacing was excruciatingly slow at times.");
    testCases.put(
        "Mixed_Contrast_2",
        "I really wanted to love this, but the ending completely ruined the experience.");
    testCases.put(
        "Mixed_Contrast_3",
        "It is certainly an improvement over their previous disaster, but still not quite perfect.");

    // --- Negation & Litotes (Double Negatives) ---
    testCases.put(
        "Negation_Complex", "I can't say that I was disappointed, it was actually not unpleasant.");
    testCases.put(
        "Negation_Subtle",
        "It wasn't exactly the best meal I've ever had, but it wasn't terrible either.");

    // --- Sarcasm (Very hard for NLP) ---
    testCases.put("Sarcasm_1", "Oh, fantastic. Another delay. Just what I needed today.");
    testCases.put("Sarcasm_2", "Great job deleting my database. You are a genius.");

    // --- Conditional / Regret ---
    testCases.put(
        "Conditional",
        "I would have rated this five stars if the support team had just answered my phone call.");
    testCases.put("Regret", "I wish I had known about the hidden fees before I signed up.");

    // --- Reluctant Praise ---
    testCases.put(
        "Reluctant_Praise", "I went in expecting to hate it, but I was pleasantly surprised.");

    // --- Professional/Polite Complaint ---
    testCases.put(
        "Polite_Complaint",
        "While I appreciate the effort, the execution leaves much to be desired.");
    // 4. Run Analysis
    System.out.println("\n============== ANALYSIS RESULTS ==============");

    for (Map.Entry<String, String> entry : testCases.entrySet()) {
      String category = entry.getKey();
      String text = entry.getValue();

      SentimentResult result = analyzer.analyze(text);

      printResult(category, text, result);
    }

    System.out.println("==============================================");
  }

  private static void printResult(String category, String text, SentimentResult result) {
    System.out.printf(
        """
                [%s]
                Text:  "%s"
                Score: %.2f | Type: %s
                -----------------------------------
                """,
        category, text, result.score(), result.type());
  }
}
