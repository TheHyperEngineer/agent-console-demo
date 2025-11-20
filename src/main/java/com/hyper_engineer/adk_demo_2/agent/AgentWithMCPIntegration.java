package com.hyper_engineer.adk_demo_2.agent;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.BaseTool;
import com.google.adk.tools.mcp.McpToolset;
import com.google.adk.tools.mcp.SseServerParameters;
import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.AgentProvider;

import java.time.LocalDate;
import java.util.List;

/**
 * This agent calls an MCP server.
 * STDIO, Server-Sent Event, and Streamable HTTP MCP servers are supported.
 */
public class AgentWithMCPIntegration implements AgentProvider {
    @Override
    public BaseAgent getAgent() {

        // Server-Sent Events MCP server
        SseServerParameters params = SseServerParameters.builder()
                .url("http://localhost:8089/mcp/sse")
                .build();

        // Streamable HTTP MCP server
//        StreamableHttpServerParameters params = StreamableHttpServerParameters.builder()
//            .url("https://mn-mcp-server-1029513523185.europe-west1.run.app/mcp")
//            .build();

        try (McpToolset mcpToolset = new McpToolset(params)) {
            List<BaseTool> moonPhasesTools =
                    mcpToolset.getTools(null).toList().blockingGet();

            return LlmAgent.builder()
                    .name("Moon-Expert")
                    .model("gemini-2.5-flash")
                    .description("A moon expert")
                    .instruction("""
                            You are a knowledgeable astronomy expert
                            focusing on everything about the moon.
                            Today's date is: \
                            """ + LocalDate.now())
                    .tools(moonPhasesTools)
                    .build();
        }
    }

    public static void main(String[] args) {
        AdkWebServer.start(new AgentWithMCPIntegration().getAgent());
    }
}