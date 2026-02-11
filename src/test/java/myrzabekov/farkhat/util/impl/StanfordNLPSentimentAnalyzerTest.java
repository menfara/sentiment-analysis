package myrzabekov.farkhat.util.impl;

import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.neural.rnn.RNNCoreAnnotations;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.sentiment.SentimentCoreAnnotations;
import edu.stanford.nlp.trees.Tree;
import edu.stanford.nlp.util.CoreMap;
import myrzabekov.farkhat.util.SentimentAnalyzer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StanfordNLPSentimentAnalyzerTest extends AbstractSentimentAnalyzerTest {

  private StanfordNLPSentimentAnalyzer analyzer;

  @Mock private StanfordCoreNLP mockPipeline;
  @Mock private Annotation mockAnnotation;
  @Mock private CoreMap mockSentence;
  @Mock private Tree mockTree;
  @Mock private CoreLabel mockLabel;

  @BeforeEach
  void setUp() {
    analyzer = new StanfordNLPSentimentAnalyzer();
    ReflectionTestUtils.setField(analyzer, "pipeline", mockPipeline);

    // Common setup for all calls to avoid NPEs in the pipeline
    lenient()
        .when(mockAnnotation.get(CoreAnnotations.SentencesAnnotation.class))
        .thenReturn(Collections.singletonList(mockSentence));
    lenient()
        .when(mockSentence.get(SentimentCoreAnnotations.SentimentAnnotatedTree.class))
        .thenReturn(mockTree);
    lenient().when(mockTree.label()).thenReturn(mockLabel);
  }

  @Override
  protected SentimentAnalyzer getAnalyzer() {
    return analyzer;
  }

  @Override
  protected void mockPositiveSentiment(String text) {
    // Setup pipeline to accept this specific text
    when(mockPipeline.process(text)).thenReturn(mockAnnotation);
    // 3 = Positive in Stanford
    when(mockLabel.get(RNNCoreAnnotations.PredictedClass.class)).thenReturn(3);
  }

  @Override
  protected void mockNegativeSentiment(String text) {
    when(mockPipeline.process(text)).thenReturn(mockAnnotation);
    // 1 = Negative in Stanford
    when(mockLabel.get(RNNCoreAnnotations.PredictedClass.class)).thenReturn(1);
  }

  @Override
  protected void mockNeutralSentiment(String text) {
    when(mockPipeline.process(text)).thenReturn(mockAnnotation);
    // 2 = Neutral in Stanford
    when(mockLabel.get(RNNCoreAnnotations.PredictedClass.class)).thenReturn(2);
  }
}
