package com.samshodan.agents.service.impl;

import com.samshodan.agents.model.AgentResponse;
import com.samshodan.agents.service.AgentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ShoppingAgentService extends AgentService {

    private static final String AGENT_TYPE = "Shopping Agent";
    private static final String MODEL_NAME = "Shopping LLM";

    public ShoppingAgentService(ChatClient chatClient) {
        super(chatClient);
    }

    public AgentResponse handleShoppingQuery(String query) {
        String response = generateResponse(query,
                "shopping assistant expert in product recommendations, prices, and shopping advice");

        return new AgentResponse(AGENT_TYPE, response, MODEL_NAME);
    }
}
