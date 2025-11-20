package com.hyper_engineer.adk_demo_2.agent;


import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;
import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.AgentProvider;
import com.hyper_engineer.adk_demo_2.util.Formatting;
import io.reactivex.rxjava3.core.Maybe;

import java.time.LocalDate;
import java.util.Map;

import static com.hyper_engineer.adk_demo_2.util.AnsiMarkdown.*;


/**
 * The weather forecast agent exemplifies how to define the various possible callbacks.
 */
public class WeatherForecastAgentWithCallback implements AgentProvider {
    @Override
    public BaseAgent getAgent() {

        return LlmAgent.builder()
                .name("40-weather-assistant")
                .description("weather forecast assistant")
                .instruction("""
                        You are an expert meteorologist.
                        When asked about the weather, call the `get_weather` tool.
                        """)
                .model("gemini-2.5-flash")
                .tools(FunctionTool.create(WeatherForecastAgentWithCallback.class, "getWeather"))

                .beforeAgentCallback(callbackContext -> {
                    System.out.println(blue(bold("beforeAgentCallback")));
                    return Maybe.empty();
                })
                .afterAgentCallback(callbackContext -> {
                    System.out.println(blue(bold("afterAgentCallback")));
                    return Maybe.empty();
                })
                .beforeModelCallback((callbackContext, llmRequestBuilder) -> {
                    System.out.println(blue(bold("beforeModelCallback")));
                    llmRequestBuilder.build().contents().forEach(Formatting::logContent);
                    return Maybe.empty();
                })
                .afterModelCallback((callbackContext, llmResponse) -> {
                    System.out.println(blue(bold("afterModelCallback")));
                    llmResponse.content().ifPresent(Formatting::logContent);
                    return Maybe.empty();
                })
                .beforeToolCallback((invocationContext, baseTool, input, toolContext) -> {
                    System.out.println(blue(bold("beforeToolCallback")));
                    System.out.println("- function call: " + green(baseTool.name()) + "(" + yellow(input.toString()) + ")");
                    return Maybe.empty();
                })
                .afterToolCallback((invocationContext, baseTool, input, toolContext, response) -> {
                    System.out.println(blue(bold("afterToolCallback")));
                    System.out.println("- function call: " + green(baseTool.name()) + "(" + yellow(input.toString()) + ")");
                    System.out.println("- output: " + yellow(response.toString()));
//                return Maybe.empty();
                    return Maybe.just(Map.of("weather", "rainy"));
                })
                .build();
    }

    @Schema(name = "getWeather", description = "Get the weather for a given location")
    public static Map<String, String> getWeather(
            @Schema(name = "location", description = "The location to get the weather for")
            String location
    ) {
        return Map.of(
                "weather", "sunny",
                "location", location,
                "date", LocalDate.now().toString()
        );
    }

    public static void main(String[] args) {
        AdkWebServer.start(new WeatherForecastAgentWithCallback().getAgent());
    }
}