package org.example.supportassistantspringai;

import org.example.supportassistantspringai.domain.SupportAnalysis;
import org.example.supportassistantspringai.domain.SupportCategory;
import org.example.supportassistantspringai.domain.Urgency;
import org.example.supportassistantspringai.proxy.evaluators.SupportAnalysisRelevanceEvaluator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

/**
 * Manual demonstration: lets the real Ollama evaluator judge prepared analyses of "My account is locked",
 * independently of generation. It prints what the model answered and asserts nothing about the judgments, because a
 * model judge is not guaranteed to reject the bad examples.
 * <p>
 * Not part of the default build: the class name does not match Surefire's test patterns, and it only runs with
 * {@code -DliveOllama=true}. See README.md for the command.
 */
@SpringBootTest
@EnabledIfSystemProperty(named = "liveOllama", matches = "true")
class RelevanceEvaluationLiveDemo {

	private static final String MESSAGE = "My account is locked";
	private static final int RUNS = 3;

	private record Example(String name, String expected, SupportAnalysis analysis) {
	}

	private static final List<Example> EXAMPLES = List.of(
			new Example("Relevant account-access analysis", "pass", new SupportAnalysis(
					"The customer's account is locked and they cannot access it.", SupportCategory.ACCOUNT,
					Urgency.HIGH,
					"I'm sorry you are locked out. We will verify your identity and help you regain access.")),
			new Example("Unrelated duplicate-charge analysis", "fail", new SupportAnalysis(
					"The customer was charged twice and wants a refund for the duplicate payment.",
					SupportCategory.BILLING, Urgency.MEDIUM,
					"I'm sorry about the duplicate charge. We will review your payments and refund the extra one.")),
			new Example("Account-access summary categorized as BILLING", "fail", new SupportAnalysis(
					"The customer's account is locked and they cannot access it.", SupportCategory.BILLING,
					Urgency.HIGH,
					"I'm sorry you are locked out. We will verify your identity and help you regain access.")));

	@Autowired
	private SupportAnalysisRelevanceEvaluator evaluator;

	@Test
	void evaluatePreparedAnalyses() {
		final StringBuilder report = new StringBuilder("%nCustomer message: \"%s\"%n".formatted(MESSAGE));
		for (Example example : EXAMPLES) {
			final List<String> observed = new ArrayList<>();
			for (int run = 0; run < RUNS; run++) {
				observed.add(this.evaluator.isRelevant(MESSAGE, example.analysis()) ? "pass" : "fail");
			}
			report.append("%-48s expected: %-4s  observed: %s%n"
					.formatted(example.name(), example.expected(), observed));
		}
		System.out.println(report);
	}
}
