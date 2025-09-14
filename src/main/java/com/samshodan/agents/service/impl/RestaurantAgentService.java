package com.samshodan.agents.service.impl;

import com.samshodan.agents.model.AgentResponse;
import com.samshodan.agents.service.AgentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class RestaurantAgentService extends AgentService {

    private static final String AGENT_TYPE = "Restaurant Agent";
    private static final String MODEL_NAME = "Restaurant LLM";

    public RestaurantAgentService(ChatClient chatClient) {
        super(chatClient);
    }

    public AgentResponse handleRestaurantQuery(String query) {
        String response = generateResponse(query,
                "restaurant expert specializing in cuisine recommendations, reservations, and dining advice");

        return new AgentResponse(AGENT_TYPE, response, MODEL_NAME);
    }
}
