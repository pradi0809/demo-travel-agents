package com.samshodan.agents.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgentResponse {
    private String agentType;
    private String response;
    private String modelUsed;
    private Map<String, Object> metadata;

    public AgentResponse(String agentType, String response, String modelUsed) {
        this.agentType = agentType;
        this.response = response;
        this.modelUsed = modelUsed;
    }
}
