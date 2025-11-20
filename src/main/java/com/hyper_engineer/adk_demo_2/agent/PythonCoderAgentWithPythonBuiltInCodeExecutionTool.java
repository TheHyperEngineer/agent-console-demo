package com.hyper_engineer.adk_demo_2.agent;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.BuiltInCodeExecutionTool;
import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.AgentProvider;

/**
 * This Python coder agent uses the Python built-in code execution tool
 * to create Python code and execute it to answer complex logic or mathematical problems.
 */
public class PythonCoderAgentWithPythonBuiltInCodeExecutionTool implements AgentProvider {
    @Override
    public BaseAgent getAgent() {
        return LlmAgent.builder()
                .name("24-python-code-agent")
                .description("Agent to do execute some programming logic with Python.")
                .instruction("""
                        You are a helpful Python developer that can implement algorithms in Python.
                        Use your built-in Python code execution capabilities to implement and execute Python code.
                        """)
                .model("gemini-2.5-flash")
                .tools(new BuiltInCodeExecutionTool())
                .build();
    }

    public static void main(String[] args) {
        AdkWebServer.start(new PythonCoderAgentWithPythonBuiltInCodeExecutionTool().getAgent());
    }
}