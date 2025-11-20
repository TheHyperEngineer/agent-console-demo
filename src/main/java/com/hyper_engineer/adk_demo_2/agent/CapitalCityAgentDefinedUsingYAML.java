package com.hyper_engineer.adk_demo_2.agent;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.ConfigAgentUtils;
import com.google.adk.agents.ConfigAgentUtils.ConfigurationException;
import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.AgentProvider;

import java.nio.file.Path;

/**
 * This agent is defined inside a YAML definition file.
 */
public class CapitalCityAgentDefinedUsingYAML implements AgentProvider {
    @Override
    public BaseAgent getAgent() {
        try {
            Path path = Path.of("src/main/resources/capital-city/capital-city.yaml");
            return ConfigAgentUtils.fromConfig(path.toString());
        } catch (ConfigurationException ce) {
            throw new RuntimeException(ce);
        }
    }

    public static void main(String[] args) {
        AdkWebServer.start(new CapitalCityAgentDefinedUsingYAML().getAgent());
    }
}