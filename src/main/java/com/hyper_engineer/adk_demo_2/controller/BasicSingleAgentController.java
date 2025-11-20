package com.hyper_engineer.adk_demo_2.controller;

import com.google.adk.agents.RunConfig;
import com.google.adk.events.Event;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import com.hyper_engineer.adk_demo_2.agent.BasicSingleAgent;
import com.hyper_engineer.adk_demo_2.service.H2SessionService;
import io.reactivex.rxjava3.core.Flowable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class BasicSingleAgentController {

    private final BasicSingleAgent basicSingleAgent;
    private final H2SessionService h2SessionService;

    public BasicSingleAgentController(BasicSingleAgent basicSingleAgent, H2SessionService h2SessionService) {
        this.h2SessionService = h2SessionService;
        // Cast is safe because BasicSingleAgent returns LlmAgent
        this.basicSingleAgent = basicSingleAgent;
    }

    @GetMapping("/ask-science-teacher")
    public String askScienceTeacher(@RequestParam String userQuestion) {
        // Synchronous call to the agent
        Session session = h2SessionService.createSession("adk-demo2", "csuraj").blockingGet();
        Content userMsg = Content.fromParts(Part.fromText(userQuestion));

        RunConfig runConfig = RunConfig.builder().build();
        InMemoryRunner runner = new InMemoryRunner(basicSingleAgent.getAgent());

        Flowable<Event> events = runner.runAsync(session.userId(), session.id(), userMsg, runConfig);
        StringBuilder response = new StringBuilder();
        events.blockingForEach(event -> {
            if (event.finalResponse()) {
                response.append(event.stringifyContent());
            }
        });
        return response.toString();
    }
}
