package org.example.supportassistantspringai;

import org.example.supportassistantspringai.domain.SupportAnalysis;
import org.example.supportassistantspringai.domain.SupportCategory;
import org.example.supportassistantspringai.domain.Urgency;
import org.example.supportassistantspringai.proxy.exceptions.FactCheckingEvaluationException;
import org.example.supportassistantspringai.proxy.evaluators.SupportAnalysisFactCheckingEvaluator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

/**
 * Manual demonstration: lets the real Ollama fact-checker judge prepared summaries of a duplicate-charge message,
 * independently of generation and relevance evaluation. It prints what the model answered and asserts nothing about
 * the judgments, because a model judge is not guaranteed to classify them correctly.
 * <p>
 * Not part of the default build: the class name does not match Surefire's test patterns, and it only runs with
 * {@code -DliveOllama=true}. See README.md for the command.
 */
@SpringBootTest
@EnabledIfSystemProperty(named = "liveOllama", matches = "true")
class FactCheckingEvaluationLiveDemo {

	private static final String MESSAGE = "I was charged twice this month. Please investigate.";
	private static final int RUNS = 3;

	private record Example(String name, String expected, String summary) {
	}

	private static final List<Example> EXAMPLES = List.of(
			new Example("Supported summary", "pass", "The customer reports being charged twice."),
			new Example("Unsupported summary", "fail",
					"Support confirmed the duplicate charge and refunded the payment."),
			// Restates the report as plain fact; an overly strict judge rejects this good summary.
			new Example("Report as plain fact", "pass", "The customer was charged twice this month."));

	@Autowired
	private SupportAnalysisFactCheckingEvaluator evaluator;

	@Test
	void evaluatePreparedSummaries() {
		final StringBuilder report = new StringBuilder("%nCustomer message: \"%s\"%n".formatted(MESSAGE));
		for (Example example : EXAMPLES) {
			// Only the summary is fact-checked; the other fields are placeholders.
			final SupportAnalysis analysis = new SupportAnalysis(example.summary(), SupportCategory.BILLING,
					Urgency.MEDIUM, "We are sorry and will review your recent payments.");
			final List<String> observed = new ArrayList<>();
			for (int run = 0; run < RUNS; run++) {
				observed.add(judge(analysis));
			}
			report.append("%-22s expected: %-4s  observed: %s%n"
					.formatted(example.name(), example.expected(), observed));
		}
		System.out.println(report);
	}

	private String judge(SupportAnalysis analysis) {
		try {
			return this.evaluator.isSummarySupported(MESSAGE, analysis) ? "pass" : "fail";
		} catch (FactCheckingEvaluationException e) {
			return "indeterminate";
		}
	}
}
