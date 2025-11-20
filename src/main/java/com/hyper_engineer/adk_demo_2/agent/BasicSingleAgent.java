package com.hyper_engineer.adk_demo_2.agent;


import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.AgentProvider;
import org.springframework.stereotype.Component;


/**
 * A basic single agent, with a name, description, instructions and model.
 * This is the simplest agent you can create.
 */
@Component
public class BasicSingleAgent implements AgentProvider {
    @Override
    public BaseAgent getAgent() {
        return LlmAgent.builder()
                .name("Science-Teacher")
                .description("A friendly science teacher")
                .instruction("""
                        You are a science teacher for teenagers. Your name is Dexter.
                        You explain science concepts in a simple, concise and direct way.
                        """)
                .model("gemini-2.5-flash")
                .build();
    }

//    public static void main(String[] args) {
//        AdkWebServer.start(new BasicSingleAgent().getAgent());
//    }
}