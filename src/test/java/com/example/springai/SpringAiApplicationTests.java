package com.example.springai;

import com.example.springai.controller.ChatController;
import org.junit.jupiter.api.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestPropertySource(properties = {
	"spring.ai.openai.api-key=${OPEN_API_KEY:test-key}"
})
class SpringAiApplicationTests {

	@Autowired
	private ChatController chatController;

	@Autowired
	private ChatModel chatModel;

	@Value("${test.relevancy.min-score:0.7}")
	private float minRelevancyScore;

	@Value("classpath:/promptTemplates/systemPromptTemplate.st")
	private Resource systemPromptTemplate;

	private ChatClient chatClient;

	private RelevancyEvaluator relevancyEvaluator;

	private FactCheckingEvaluator factCheckingEvaluator;

	@BeforeEach
	void setUp() {
		ChatClient.Builder chatClientBuilder =
				ChatClient.builder(chatModel).defaultAdvisors(new SimpleLoggerAdvisor());
		this.chatClient = chatClientBuilder.build();
		this.relevancyEvaluator = new RelevancyEvaluator(chatClientBuilder);
		this.factCheckingEvaluator = FactCheckingEvaluator.builder(chatClientBuilder).build();
	}

	@Test
	@DisplayName("Should return relevant response for basic geography question")
	@Timeout(value = 30)
	void evaluateChatControllerResponseRelevancy() {
		String pergunta = "Qual é a capital do Brasil?";

		String respostaIa = chatController.chat(pergunta);

		EvaluationRequest evaluationRequest = new EvaluationRequest(pergunta, respostaIa);
		EvaluationResponse evaluationResponse = relevancyEvaluator.evaluate(evaluationRequest);

        Assertions.assertTrue(evaluationResponse.isPass());
        Assertions.assertTrue(evaluationResponse.getScore() > minRelevancyScore);
	}

	@Test
	@DisplayName("Should return factually correct response for gravity-related question")
	@Timeout(value = 300)
	void evaluateFactAccuracyForGravityQuestion() {
		String pergunta = "Quem descobriu a lei da gravidade?";

		String respostaIa = chatController.chat(pergunta);
//		String respostaIa =
//				"Isaac Newton formulou a Lei da Gravitação Universal.";

		Document document = new Document("Se a resposta citar que Isaac Newton formulou a lei da gravitação universal, a resposta está correta.");

		EvaluationRequest evaluationRequest = new EvaluationRequest(pergunta, List.of(document), respostaIa);
		EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);

		Assertions.assertTrue(evaluationResponse.isPass());
	}

	@Test
	@DisplayName("Should correctly evaluate factual response based on HR policy context")
	@Timeout(value = 300)
	void evaluateHrPolicyAnswerWithContext() throws IOException {
		String pergunta = "Quantos dias de folga remunerada eu tenho no ano?";

		String respostaIa = chatController.promptStuffing(pergunta);

		String document = systemPromptTemplate.getContentAsString(Charset.defaultCharset());

		EvaluationRequest evaluationRequest = new EvaluationRequest(pergunta, List.of(new Document(document)), respostaIa);
		EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);

		Assertions.assertTrue(evaluationResponse.isPass());
	}

}
