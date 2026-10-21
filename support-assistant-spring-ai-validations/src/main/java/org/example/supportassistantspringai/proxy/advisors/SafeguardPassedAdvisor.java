package org.example.supportassistantspringai.proxy.advisors;

import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.model.ChatResponse;

public final class SafeguardPassedAdvisor implements CallAdvisor {

	private static final String MARKER = "support-assistant.passed-safeguard";

	private final int order;

	public SafeguardPassedAdvisor(int safeguardOrder) {
		this.order = safeguardOrder + 1;
	}

	public static boolean isMarked(@Nullable ChatResponse response) {
		return response != null && Boolean.TRUE.equals(response.getMetadata().get(MARKER));
	}

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		final ChatClientResponse response = chain.nextCall(request);
		if (response.chatResponse() == null) {
			return response;
		}
		final ChatResponse marked = ChatResponse.builder().from(response.chatResponse()).metadata(MARKER, true).build();
		return response.mutate().chatResponse(marked).build();
	}

	@Override
	public String getName() {
		return "SafeguardPassedAdvisor";
	}

	@Override
	public int getOrder() {
		return this.order;
	}
}
