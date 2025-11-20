package com.hyper_engineer.adk_demo_2.agent;


import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.web.AdkWebServer;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.PrebuiltVoiceConfig;
import com.google.genai.types.SpeechConfig;
import com.google.genai.types.VoiceConfig;
import com.hyper_engineer.adk_demo_2.AgentProvider;

/**
 * This second science teacher agent uses the "live" mode
 * which lets users ask questions and hear the answers.
 * It's using the Chirp 3 HD voices.
 */
public class BasicSingleAgentWithSpeechConfig implements AgentProvider {
    @Override
    public BaseAgent getAgent() {
        return LlmAgent.builder()
                .name("Science-teacher-live")
                .description("A friendly science teacher")
                .instruction("""
                        You are a science teacher for teenagers.
                        You explain science concepts in a simple, concise and direct way.
                        """)
                .model("gemini-2.5-flash-preview-native-audio-dialog")
                .generateContentConfig(GenerateContentConfig.builder()
                        .speechConfig(SpeechConfig.builder()
//                    .languageCode("fr-FR")
                                .languageCode("en-US")
                                .voiceConfig(VoiceConfig.builder()
                                        .prebuiltVoiceConfig(PrebuiltVoiceConfig.builder()
                                                // All Chirp 3 HD voices
                                                // https://cloud.google.com/text-to-speech/docs/chirp3-hd
//                            .voiceName("fr-FR-Chirp3-HD-Charon")
                                                .voiceName("en-US-Chirp3-HD-Fenrir")
                                                .build())
                                        .build())
                                .build())
                        .build())
                .build();
    }

    public static void main(String[] args) {
        System.setProperty(
                "org.apache.tomcat.websocket.DEFAULT_BUFFER_SIZE",
                String.valueOf(10 * 1024 * 1024)
        );

        AdkWebServer.start(new BasicSingleAgentWithSpeechConfig().getAgent());
    }
}