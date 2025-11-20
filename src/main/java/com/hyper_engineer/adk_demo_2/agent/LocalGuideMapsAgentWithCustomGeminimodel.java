package com.hyper_engineer.adk_demo_2.agent;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.models.Gemini;
import com.google.adk.models.LlmRequest;
import com.google.adk.models.LlmResponse;
import com.google.adk.web.AdkWebServer;
import com.google.genai.Client;
import com.google.genai.types.*;
import com.hyper_engineer.adk_demo_2.AgentProvider;
import io.reactivex.rxjava3.core.Flowable;

/**
 * This touristic local guide implements a custom Gemini model
 * to automatically configure the LlmRequest sent to Gemini
 * to ground answers with results from Google Maps.
 * <br>
 * Note: Works only when using Gemini via Vertex AI.
 */
public class LocalGuideMapsAgentWithCustomGeminimodel implements AgentProvider {

    static class CustomGemini extends Gemini {
        public CustomGemini(String modelName, Client apiClient) {
            super(modelName, apiClient);
        }

        @Override
        public Flowable<LlmResponse> generateContent(LlmRequest llmRequest, boolean stream) {
            LlmRequest requestWithMapsTool = llmRequest.toBuilder()
                    .config(GenerateContentConfig.builder()
                            .tools(
                                    Tool.builder().googleMaps(GoogleMaps.builder()
//                            .authConfig(AuthConfig.builder()
//                                .apiKeyConfig(ApiKeyConfig.builder()
//                                    .apiKeyString(System.getenv("GOOGLE_MAPS_API_KEY"))
//                                    .build())
//                                .build())
                                            .build())
                            )
                            .toolConfig(ToolConfig.builder()
                                    .retrievalConfig(RetrievalConfig.builder()
                                            .latLng(LatLng.builder()
                                                    // Antwerp coordinates
                                                    .latitude(51.217468)
                                                    .longitude(4.421192)
                                                    .build())
                                            .build())
                                    .build())
                            .build())
                    .build();
            return super.generateContent(requestWithMapsTool, stream);
        }
    }

    @Override
    public BaseAgent getAgent() {
        Client client = Client.builder()
                .project("genai-java-demos")
                .location("europe-west1")
                .vertexAI(true)
                .build();

        return LlmAgent.builder()
                .name("26-local-guide-agent")
                .description("A local guide agent")
                .instruction("""
                        You're a local tourist guide
                        who knows everything about cool things to visit.
                        """)
                .model(new CustomGemini("gemini-2.5-flash", client))
                .build();
    }

    public static void main(String[] args) {
        AdkWebServer.start(new LocalGuideMapsAgentWithCustomGeminimodel().getAgent());
    }
}