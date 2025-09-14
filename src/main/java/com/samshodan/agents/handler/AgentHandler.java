package com.samshodan.agents.handler;

import com.samshodan.agents.model.AgentResponse;
import com.samshodan.agents.service.impl.OrchestratorService;
import com.samshodan.agents.service.impl.RestaurantAgentService;
import com.samshodan.agents.service.impl.ShoppingAgentService;
import com.samshodan.agents.service.impl.TravelAgentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/agents")
public class AgentHandler {

    private final TravelAgentService travelAgentService;
    private final ShoppingAgentService shoppingAgentService;
    private final RestaurantAgentService restaurantAgentService;
    private final OrchestratorService orchestratorService;

    public AgentHandler(TravelAgentService travelAgentService,
                           ShoppingAgentService shoppingAgentService,
                           RestaurantAgentService restaurantAgentService,
                           OrchestratorService orchestratorService) {
        this.travelAgentService = travelAgentService;
        this.shoppingAgentService = shoppingAgentService;
        this.restaurantAgentService = restaurantAgentService;
        this.orchestratorService = orchestratorService;
    }

    // Individual agent endpoints
    @PostMapping("/travel")
    public AgentResponse handleTravelRequest(@RequestBody String query) {
        return travelAgentService.handleTravelQuery(query);
    }

    @PostMapping("/shopping")
    public AgentResponse handleShoppingRequest(@RequestBody String query) {
        return shoppingAgentService.handleShoppingQuery(query);
    }

    @PostMapping("/restaurant")
    public AgentResponse handleRestaurantRequest(@RequestBody String query) {
        return restaurantAgentService.handleRestaurantQuery(query);
    }

    // Orchestrator endpoints
    @PostMapping("/orchestrate")
    public AgentResponse orchestrateRequest(@RequestBody String query) {
        return orchestratorService.orchestrateQuery(query);
    }

    @PostMapping("/smart-orchestrate")
    public AgentResponse smartOrchestrateRequest(@RequestBody String query) {
        return orchestratorService.handleSmartMultiAgentQuery(query);
    }

    @PostMapping("/sequential")
    public AgentResponse sequentialProcessing(@RequestBody String query) {
        return orchestratorService.handleSequentialProcessing(query);
    }

    @PostMapping("/sequential/v2")
    public AgentResponse sequentialProcessingV2(@RequestBody String query) {
        return orchestratorService.handleSequentialProcessingV2(query);
    }

    @PostMapping("/all")
    public Map<String, AgentResponse> getAllAgentResponses(@RequestBody String query) {
        return orchestratorService.getAllAgentResponses(query);
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Multi-Agent System is running! Available agents: travel, shopping, restaurant, orchestrator";
    }

    @GetMapping
    public Map<String, String> listAgents() {
        return Map.of(
                "travel", "Travel planning and recommendations",
                "shopping", "Product recommendations and shopping advice",
                "restaurant", "Dining recommendations and reservations",
                "orchestrator", "Intelligent query routing to appropriate agents",
                "smart-orchestrator", "AI-powered multi-agent coordination",
                "sequential", "Sequential agent processing pipeline"
        );
    }
}
