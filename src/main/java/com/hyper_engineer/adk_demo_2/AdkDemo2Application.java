package com.hyper_engineer.adk_demo_2;

import com.google.adk.web.AdkWebServer;
import com.hyper_engineer.adk_demo_2.agent.*;

public class AdkDemo2Application {

    public static void main(String[] args) {
        AdkWebServer.start(
                new BasicSingleAgent().getAgent(),
                new BasicSingleAgentWithSpeechConfig().getAgent(),
                new BasicStockTickerAgentWithFunctionTools().getAgent(),
                new LatestNewsAgentWithBuiltInGoogleSearchTool().getAgent(),
                new PythonCoderAgentWithPythonBuiltInCodeExecutionTool().getAgent(),
//                new LocalGuideMapsAgentWithCustomGeminimodel().getAgent(),
//                new AgentWithMCPIntegration().getAgent(),
                new SearchAndTweetSubAgents().getAgent(),
                new TripPlannerSequentialWorkflowAgent().getAgent(),
                new CompanyDetectiveParallelAgent().getAgent(),
                new CodeRefinerLoopAgentWithExit().getAgent(),
                new WeatherForecastAgentWithCallback().getAgent(),
                new CoffeeBaristaAgentWithLangChain4jSupportToOllamaModels().getAgent(),
                new CapitalCityAgentDefinedUsingYAML().getAgent(),
                new ImageEditorAgentNanoBanana().getAgent()
        );
    }

}
