package com.samshodan.agents.service.impl;

import com.samshodan.agents.model.AgentResponse;
import com.samshodan.agents.service.AgentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class TravelAgentService extends AgentService {

    private static final String AGENT_TYPE = "Travel Agent";
    private static final String MODEL_NAME = "Travel LLM";

    public TravelAgentService(ChatClient chatClient) {
        super(chatClient);
    }

    public AgentResponse handleTravelQuery(String query) {
        String response = generateResponse(query,
                "professional travel agent specializing in flights, hotels, and itineraries");

        return new AgentResponse(AGENT_TYPE, response, MODEL_NAME);
    }
}
