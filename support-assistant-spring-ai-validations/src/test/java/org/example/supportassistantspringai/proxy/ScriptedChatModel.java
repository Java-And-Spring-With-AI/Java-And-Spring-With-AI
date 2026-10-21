package org.example.supportassistantspringai.proxy;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.ArrayList;
import java.util.List;

/**
 * A ChatModel that returns prepared answers in order (repeating the last one) and records every prompt,
 * so tests can count model calls and inspect what was sent without a running Ollama server.
 */
public class ScriptedChatModel implements ChatModel {

	private List<String> answers;
	private RuntimeException failure;
	private final List<Prompt> prompts = new ArrayList<>();

	public ScriptedChatModel(String... answers) {
		script(answers);
	}

	/** Replaces the prepared answers and forgets the recorded prompts. */
	public void script(String... answers) {
		this.answers = List.of(answers);
		this.failure = null;
		this.prompts.clear();
	}

	/** Makes every call fail with the given exception, as an unreachable provider would. */
	public void scriptFailure(RuntimeException failure) {
		script();
		this.failure = failure;
	}

	@Override
	public ChatResponse call(Prompt prompt) {
		this.prompts.add(prompt);
		if (this.failure != null) {
			throw this.failure;
		}
		final String answer = this.answers.get(Math.min(this.prompts.size(), this.answers.size()) - 1);
		return new ChatResponse(List.of(new Generation(new AssistantMessage(answer))));
	}

	public int callCount() {
		return this.prompts.size();
	}

	public List<Prompt> prompts() {
		return this.prompts;
	}
}
