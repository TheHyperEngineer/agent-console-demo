package com.hyper_engineer.adk_demo_2.agent;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.GoogleSearchTool;
import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.AgentProvider;

import java.time.LocalDate;

/**
 * This news search agent uses a built-in tool: the Google Search tool.
 * It allows answers to be grounded in the latest news, as found on Google Search.
 */
public class LatestNewsAgentWithBuiltInGoogleSearchTool implements AgentProvider {
    @Override
    public BaseAgent getAgent() {
        return LlmAgent.builder()
                .name("22-news-search-agent")
                .description("A news search agent")
                .instruction("""
                        You are a news search agent.
                        Use the `google_search` tool
                        when asked to search for recent events and information.
                        Today is \
                        """ + LocalDate.now())
                .model("gemini-2.5-flash")
                .tools(new GoogleSearchTool())
                .build();
    }

    public static void main(String[] args) {
        AdkWebServer.start(new LatestNewsAgentWithBuiltInGoogleSearchTool().getAgent());
    }
}