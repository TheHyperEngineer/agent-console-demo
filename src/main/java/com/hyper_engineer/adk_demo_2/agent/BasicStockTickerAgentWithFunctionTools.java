package com.hyper_engineer.adk_demo_2.agent;


import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;
import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.AgentProvider;

import java.util.Map;
import java.util.Random;

/**
 * This stock exchange ticker agent shows how to use function tools.
 * By defining a method annotated with @Schema, with names and descriptions,
 * the LLM is able to understand that it requests to call this tool
 * to be able to fulfill the user's request.
 */
public class BasicStockTickerAgentWithFunctionTools implements AgentProvider {
    public static final Random RANDOM = new Random();

    @Override
    public BaseAgent getAgent() {
        return LlmAgent.builder()
                .name("Stock-ticker")
                .description("Stock exchange ticker expert")
                .instruction("""
                        You are a stock exchange ticker expert.
                        When asked about the stock price of a company,
                        use the `lookup_stock_ticker` tool to find the information.
                        """)
                .model("gemini-2.5-flash")
                .tools(FunctionTool.create(BasicStockTickerAgentWithFunctionTools.class, "lookupStockTicker"))
                .build();
    }

    @Schema(
            name = "lookup_stock_ticker",
            description = "Lookup stock price for a given company or ticker"
    )
    public static Map<String, String> lookupStockTicker(
            @Schema(
                    name = "company_name_or_stock_ticker",
                    description = "The company name or stock ticker to lookup"
            )
            String ticker) {
        if (ticker.equalsIgnoreCase("DEVOXX")) {
            return Map.of(
                    "error",
                    "Impossible to look up the stock price for DEVOXX"
            );
        } else {
            return Map.of(
                    "stock_price",
                    String.valueOf(RANDOM.nextDouble() * 300)
            );
        }
    }

    public static void main(String[] args) {
        AdkWebServer.start(new BasicStockTickerAgentWithFunctionTools().getAgent());
    }
}