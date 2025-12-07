package myrzabekov.farkhat.util.impl;

import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.neural.rnn.RNNCoreAnnotations;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.sentiment.SentimentCoreAnnotations;
import edu.stanford.nlp.trees.Tree;
import edu.stanford.nlp.util.CoreMap;
import lombok.extern.slf4j.Slf4j;
import myrzabekov.farkhat.entity.SentimentType;
import myrzabekov.farkhat.util.SentimentAnalyzer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Анализатор на основе Stanford CoreNLP Использует глубокое обучение (Recursive Neural Tensor
 * Network)
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "sentiment.analyzer.type", havingValue = "stanford")
public class StanfordNLPSentimentAnalyzer implements SentimentAnalyzer {

  private StanfordCoreNLP pipeline;

  @PostConstruct
  public void init() {
    log.info("Initializing Stanford CoreNLP Sentiment Analyzer...");
    Properties props = new Properties();
    props.setProperty("annotators", "tokenize,ssplit,parse,sentiment");
    props.setProperty("parse.model", "edu/stanford/nlp/models/lexparser/englishPCFG.ser.gz");
    props.setProperty("sentiment.model", "edu/stanford/nlp/models/sentiment/sentiment.ser.gz");

    pipeline = new StanfordCoreNLP(props);
    log.info("Stanford CoreNLP initialized successfully");
  }

  @Override
  public SentimentResult analyze(String text) {
    if (text == null || text.trim().isEmpty()) {
      log.warn("Empty text provided for sentiment analysis");
      return new SentimentResult(0.0, SentimentType.NEUTRAL, 0, 0, 0);
    }

    SentimentResult sentimentResult =
        new SentimentResult(0.0, SentimentType.NEUTRAL, 0, 0, text.split("\\s+").length);
    try {
      Annotation annotation = pipeline.process(text);
      List<CoreMap> sentences = annotation.get(CoreAnnotations.SentencesAnnotation.class);

      if (sentences == null || sentences.isEmpty()) {
        return sentimentResult;
      }

      // Анализируем каждое предложение и усредняем
      double totalScore = 0.0;
      int positiveCount = 0;
      int negativeCount = 0;

      for (CoreMap sentence : sentences) {
        Tree tree = sentence.get(SentimentCoreAnnotations.SentimentAnnotatedTree.class);
        int sentimentValue = RNNCoreAnnotations.getPredictedClass(tree);

        // Stanford возвращает 0-4: 0=Very Negative, 1=Negative, 2=Neutral, 3=Positive, 4=Very
        // Positive
        double normalizedScore = (sentimentValue - 2.0) / 2.0; // Преобразуем в [-1, 1]
        totalScore += normalizedScore;

        if (sentimentValue > 2) positiveCount++;
        else if (sentimentValue < 2) negativeCount++;
      }

      double avgScore = totalScore / sentences.size();
      SentimentType type = SentimentType.fromScore(avgScore);
      int totalWords = text.split("\\s+").length;

      log.debug(
          "Stanford NLP analyzer: score={}, type={}, sentences={}",
          avgScore,
          type,
          sentences.size());

      return new SentimentResult(avgScore, type, positiveCount, negativeCount, totalWords);

    } catch (Exception e) {
      log.error("Error analyzing sentiment with Stanford NLP", e);
      return sentimentResult;
    }
  }

  @Override
  public boolean hasEmotionalContent(String text) {
    if (text == null || text.trim().isEmpty()) {
      return false;
    }

    SentimentResult result = analyze(text);
    return Math.abs(result.score()) > 0.2;
  }

  @Override
  public String getAnalyzerInfo() {
    return "Stanford CoreNLP Sentiment Analyzer v4.5.0 (RNTN)";
  }

  @Override
  public Map<String, Integer> getStatistics() {
    Map<String, Integer> stats = new HashMap<>();
    stats.put("model", 1); // RNTN model
    stats.put("languages", 1); // English only
    return stats;
  }
}
