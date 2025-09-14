package com.samshodan.agents.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AgentService {
    protected final ChatClient chatClient;

    public AgentService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    protected String generateResponse(String prompt, String agentContext) {
        return chatClient.prompt()
                .system(systemPrompt -> systemPrompt
                        .text("You are a {agent_context}. Please respond professionally and helpfully.")
                        .param("agent_context", agentContext)
                )
                .user(prompt)
                .call()
                .content();
    }
}
