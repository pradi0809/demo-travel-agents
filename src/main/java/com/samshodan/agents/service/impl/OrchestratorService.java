package com.samshodan.agents.service.impl;

import com.samshodan.agents.model.AgentResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrchestratorService {

    private final ChatClient chatClient;
    private final TravelAgentService travelAgentService;
    private final ShoppingAgentService shoppingAgentService;
    private final RestaurantAgentService restaurantAgentService;

    public OrchestratorService(ChatClient chatClient,
                               TravelAgentService travelAgentService,
                               ShoppingAgentService shoppingAgentService,
                               RestaurantAgentService restaurantAgentService) {
        this.chatClient = chatClient;
        this.travelAgentService = travelAgentService;
        this.shoppingAgentService = shoppingAgentService;
        this.restaurantAgentService = restaurantAgentService;
    }

    public AgentResponse orchestrateQuery(String query) {
        // First, determine which agent(s) should handle this query
        String agentDecision = determineAgentForQuery(query);

        // Process based on the decision
        switch (agentDecision.toLowerCase()) {
            case "travel":
                return travelAgentService.handleTravelQuery(query);
            case "shopping":
                return shoppingAgentService.handleShoppingQuery(query);
            case "restaurant":
                return restaurantAgentService.handleRestaurantQuery(query);
            case "multi":
                return handleMultiAgentQuery(query);
            default:
                return handleGeneralQuery(query);
        }
    }

    private String determineAgentForQuery(String query) {
        return chatClient.prompt()
                .system("""
                You are an intelligent agent router. Analyze the user query and determine which specialized agent should handle it.
                Available agents: travel, shopping, restaurant, multi (for queries requiring multiple agents), general (for other queries).
                
                Respond with ONLY one of these words: travel, shopping, restaurant, multi, general.
                
                Examples:
                - "Book a flight to Paris" -> "travel"
                - "Find good laptops under $1000" -> "shopping"
                - "Recommend Italian restaurants" -> "restaurant"
                - "I need to plan a trip and buy travel gear" -> "multi"
                - "Tell me a joke" -> "general"
                """)
                .user(query)
                .call()
                .content()
                .trim()
                .toLowerCase();
    }

    private AgentResponse handleMultiAgentQuery(String query) {
        // Extract different aspects of the query and route to appropriate agents
        StringBuilder combinedResponse = new StringBuilder();
        combinedResponse.append("I'll help you with multiple aspects of your request:\n\n");

        // Check for travel-related aspects
        if (containsTravelKeywords(query)) {
            AgentResponse travelResponse = travelAgentService.handleTravelQuery(query);
            combinedResponse.append("✈️ Travel Assistance:\n").append(travelResponse.getResponse()).append("\n\n");
        }

        // Check for shopping-related aspects
        if (containsShoppingKeywords(query)) {
            AgentResponse shoppingResponse = shoppingAgentService.handleShoppingQuery(query);
            combinedResponse.append("🛍️ Shopping Assistance:\n").append(shoppingResponse.getResponse()).append("\n\n");
        }

        // Check for restaurant-related aspects
        if (containsRestaurantKeywords(query)) {
            AgentResponse restaurantResponse = restaurantAgentService.handleRestaurantQuery(query);
            combinedResponse.append("🍽️ Dining Assistance:\n").append(restaurantResponse.getResponse()).append("\n\n");
        }

        return new AgentResponse("Multi-Agent Orchestrator", combinedResponse.toString(), "Orchestrator LLM");
    }

    private AgentResponse handleGeneralQuery(String query) {
        String response = chatClient.prompt()
                .system("""
                You are a helpful general assistant. Provide friendly and informative responses to general queries.
                If the query seems like it should go to a specialized agent (travel, shopping, restaurant), 
                politely suggest using that specific service.
                """)
                .user(query)
                .call()
                .content();

        return new AgentResponse("General Assistant", response, "General LLM");
    }

    // Enhanced multi-agent query with AI-based routing
    public AgentResponse handleSmartMultiAgentQuery(String query) {
        // Use AI to identify which agents are needed
        String agentAnalysis = chatClient.prompt()
                .system("""
                Analyze this query and identify which specialized agents are needed.
                Respond with a JSON array of agent names: ["travel", "shopping", "restaurant"].
                Only include agents that are relevant to the query.
                """)
                .user(query)
                .call()
                .content();

        // Parse the JSON response (simplified parsing)
        List<String> requiredAgents = parseAgentList(agentAnalysis);

        StringBuilder combinedResponse = new StringBuilder();
        combinedResponse.append("Based on your query, I've coordinated with our specialized agents:\n\n");

        // Route to required agents
        if (requiredAgents.contains("travel")) {
            AgentResponse travelResponse = travelAgentService.handleTravelQuery(query);
            combinedResponse.append("✈️ Travel Expert:\n").append(travelResponse.getResponse()).append("\n\n");
        }

        if (requiredAgents.contains("shopping")) {
            AgentResponse shoppingResponse = shoppingAgentService.handleShoppingQuery(query);
            combinedResponse.append("🛍️ Shopping Expert:\n").append(shoppingResponse.getResponse()).append("\n\n");
        }

        if (requiredAgents.contains("restaurant")) {
            AgentResponse restaurantResponse = restaurantAgentService.handleRestaurantQuery(query);
            combinedResponse.append("🍽️ Dining Expert:\n").append(restaurantResponse.getResponse()).append("\n\n");
        }

        if (requiredAgents.isEmpty()) {
            combinedResponse.append("I'll handle this generally:\n")
                    .append(handleGeneralQuery(query).getResponse());
        }

        return new AgentResponse("Smart Multi-Agent", combinedResponse.toString(), "Orchestrator LLM");
    }

    private List<String> parseAgentList(String analysis) {
        // Simple parsing - in production you'd use a JSON parser
        if (analysis.contains("travel")) return List.of("travel");
        if (analysis.contains("shopping")) return List.of("shopping");
        if (analysis.contains("restaurant")) return List.of("restaurant");
        if (analysis.contains("[\"travel\"]")) return List.of("travel");
        if (analysis.contains("[\"shopping\"]")) return List.of("shopping");
        if (analysis.contains("[\"restaurant\"]")) return List.of("restaurant");
        return List.of();
    }

    // Method to get responses from all agents
    public Map<String, AgentResponse> getAllAgentResponses(String query) {
        return Map.of(
                "travel", travelAgentService.handleTravelQuery(query),
                "shopping", shoppingAgentService.handleShoppingQuery(query),
                "restaurant", restaurantAgentService.handleRestaurantQuery(query)
        );
    }

    // Method for sequential agent processing
    public AgentResponse handleSequentialProcessing(String query) {
        // Get the sequence analysis from AI
        String analysis = chatClient.prompt()
                .system("""
                Analyze this query and determine the best sequence of agents to handle it.
                Respond ONLY with a comma-separated list of agent names in the order they should process the query.
                Available agents: travel, shopping, restaurant.
                
                Example responses:
                - "travel,shopping,restaurant"
                - "shopping,travel"
                - "restaurant"
                - "travel,shopping"
                """)
                .user(query)
                .call()
                .content()
                .trim()
                .toLowerCase();

        // Parse the sequence
        List<String> sequence = parseAgentSequence(analysis);

        if (sequence.isEmpty()) {
            // Fallback: use all agents in default order if parsing fails
            sequence = List.of("travel", "shopping", "restaurant");
        }

        StringBuilder result = new StringBuilder();
        result.append("I'll process your query through our specialized agents in this sequence:\n\n");

        for (String agent : sequence) {
            switch (agent.trim()) {
                case "travel":
                    AgentResponse travelResponse = travelAgentService.handleTravelQuery(query);
                    result.append("✈️ **Travel Agent**:\n")
                            .append(travelResponse.getResponse())
                            .append("\n\n");
                    break;
                case "shopping":
                    AgentResponse shoppingResponse = shoppingAgentService.handleShoppingQuery(query);
                    result.append("🛍️ **Shopping Agent**:\n")
                            .append(shoppingResponse.getResponse())
                            .append("\n\n");
                    break;
                case "restaurant":
                    AgentResponse restaurantResponse = restaurantAgentService.handleRestaurantQuery(query);
                    result.append("🍽️ **Restaurant Agent**:\n")
                            .append(restaurantResponse.getResponse())
                            .append("\n\n");
                    break;
                default:
                    // Skip unknown agents
                    continue;
            }
        }

        // Add summary
        result.append("---\n")
                .append("✅ **Processing complete**. Your query has been handled by ")
                .append(sequence.size())
                .append(" specialized agents.");

        return new AgentResponse("Sequential Processor", result.toString(), "Orchestrator LLM");
    }

    private List<String> parseAgentSequence(String analysis) {
        List<String> sequence = new ArrayList<>();

        if (analysis == null || analysis.isBlank()) {
            return sequence;
        }

        // Clean up the response - remove any extra text and get just the comma-separated list
        String cleanedAnalysis = analysis.toLowerCase().trim();

        // Extract the comma-separated list (handle cases where AI adds extra text)
        if (cleanedAnalysis.contains("travel") || cleanedAnalysis.contains("shopping") || cleanedAnalysis.contains("restaurant")) {
            // Split by commas and filter valid agents
            String[] parts = cleanedAnalysis.split(",");
            for (String part : parts) {
                String agent = part.trim();
                if (agent.equals("travel") || agent.equals("shopping") || agent.equals("restaurant")) {
                    sequence.add(agent);
                }
            }
        }

        return sequence;
    }

    // Alternative: More robust sequential processing with fallback
    public AgentResponse handleSequentialProcessingV2(String query) {
        StringBuilder result = new StringBuilder();
        result.append("Processing your query through our specialized agent pipeline:\n\n");

        // Determine which agents are relevant
        boolean needsTravel = containsTravelKeywords(query);
        boolean needsShopping = containsShoppingKeywords(query);
        boolean needsRestaurant = containsRestaurantKeywords(query);

        // Process in logical order: travel -> shopping -> restaurant
        if (needsTravel) {
            AgentResponse travelResponse = travelAgentService.handleTravelQuery(query);
            result.append("✈️ **Travel Planning**:\n")
                    .append(travelResponse.getResponse())
                    .append("\n\n");
        }

        if (needsShopping) {
            AgentResponse shoppingResponse = shoppingAgentService.handleShoppingQuery(query);
            result.append("🛍️ **Shopping Recommendations**:\n")
                    .append(shoppingResponse.getResponse())
                    .append("\n\n");
        }

        if (needsRestaurant) {
            AgentResponse restaurantResponse = restaurantAgentService.handleRestaurantQuery(query);
            result.append("🍽️ **Dining Suggestions**:\n")
                    .append(restaurantResponse.getResponse())
                    .append("\n\n");
        }

        if (!needsTravel && !needsShopping && !needsRestaurant) {
            // Fallback to general handling
            AgentResponse generalResponse = handleGeneralQuery(query);
            result.append("🤖 **General Assistance**:\n")
                    .append(generalResponse.getResponse());
        } else {
            result.append("---\n")
                    .append("✅ **Multi-agent processing complete**. Your query has been comprehensively handled.");
        }

        return new AgentResponse("Sequential Processor V2", result.toString(), "Orchestrator LLM");
    }

    // Enhanced keyword detection methods
    private boolean containsTravelKeywords(String query) {
        String lowerQuery = query.toLowerCase();
        return lowerQuery.contains("travel") || lowerQuery.contains("trip") ||
                lowerQuery.contains("flight") || lowerQuery.contains("hotel") ||
                lowerQuery.contains("vacation") || lowerQuery.contains("destination") ||
                lowerQuery.contains("airport") || lowerQuery.contains("booking") ||
                lowerQuery.contains("journey") || lowerQuery.contains("itinerary") ||
                lowerQuery.contains("resort") || lowerQuery.contains("tour");
    }

    private boolean containsShoppingKeywords(String query) {
        String lowerQuery = query.toLowerCase();
        return lowerQuery.contains("buy") || lowerQuery.contains("shop") ||
                lowerQuery.contains("product") || lowerQuery.contains("price") ||
                lowerQuery.contains("purchase") || lowerQuery.contains("shopping") ||
                lowerQuery.contains("store") || lowerQuery.contains("item") ||
                lowerQuery.contains("market") || lowerQuery.contains("mall") ||
                lowerQuery.contains("boutique") || lowerQuery.contains("sale");
    }

    private boolean containsRestaurantKeywords(String query) {
        String lowerQuery = query.toLowerCase();
        return lowerQuery.contains("restaurant") || lowerQuery.contains("food") ||
                lowerQuery.contains("dinner") || lowerQuery.contains("lunch") ||
                lowerQuery.contains("cuisine") || lowerQuery.contains("eat") ||
                lowerQuery.contains("meal") || lowerQuery.contains("reservation") ||
                lowerQuery.contains("menu") || lowerQuery.contains("dining") ||
                lowerQuery.contains("cafe") || lowerQuery.contains("bar");
    }
}
