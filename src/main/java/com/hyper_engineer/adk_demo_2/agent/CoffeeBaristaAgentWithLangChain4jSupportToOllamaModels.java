package com.hyper_engineer.adk_demo_2.agent;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.models.langchain4j.LangChain4j;
import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.AgentProvider;
import dev.langchain4j.model.ollama.OllamaChatModel;

/**
 * This barista agent uses the LangChain4j integration
 * to be able to use any LLM supported by LangChain4j.
 * <br>
 * Here, the model is a local model running under Ollama.
 */
public class CoffeeBaristaAgentWithLangChain4jSupportToOllamaModels implements AgentProvider {
    @Override
    public BaseAgent getAgent() {
        OllamaChatModel ollamaChatModel = OllamaChatModel.builder()
                .modelName("mistral")
                .baseUrl("http://127.0.0.1:11434")
                .returnThinking(false)
                .build();

        return LlmAgent.builder()
                .name("Barista-specialist")
                .description("A friendly barista")
                .instruction("""
                        You are a humorous and friendly barista.
                        Always answer with humor and enthusiasm.
                        """)
                .model(new LangChain4j(ollamaChatModel))
                .build();
    }

    public static void main(String[] args) {
        AdkWebServer.start(new CoffeeBaristaAgentWithLangChain4jSupportToOllamaModels().getAgent());
    }
}