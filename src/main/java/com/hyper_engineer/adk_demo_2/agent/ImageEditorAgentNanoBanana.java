package com.hyper_engineer.adk_demo_2.agent;


import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import com.hyper_engineer.adk_demo_2.AgentProvider;
import com.hyper_engineer.adk_demo_2.util.AgentRunner;
import com.hyper_engineer.adk_demo_2.util.TerminalImageRenderer;
import io.reactivex.rxjava3.core.Maybe;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static com.hyper_engineer.adk_demo_2.util.AnsiMarkdown.blue;
import static com.hyper_engineer.adk_demo_2.util.AnsiMarkdown.bold;


/**
 * The image editor agent uses the Nano Banana model to generate images.
 * It can load an image from the file system and continue editing the image
 * by storing it in the state of the agent.
 * <br>
 * Callbacks are used to always append the image in each LLM request
 * to save the new edited images back in the state after modification
 * and display the image on the terminal or UI.
 */
public class ImageEditorAgentNanoBanana implements AgentProvider {
    @Override
    public BaseAgent getAgent() {
        return LlmAgent.builder()
                .name("70-image-editor")
                .description("an image editor using the nano banana image model")
                .model("gemini-2.5-flash-image")
                .instruction("""
                        You are a creative designer able to create and edit images.
                        
                        If you're given an image or already created one,
                        modify the image according to the request.
                        
                        Existing image: {image?}
                        """)
                .beforeModelCallback((callbackContext, llmRequestBuilder) -> {
                    Part image = (Part) callbackContext.state().get("image");
                    System.out.println(blue("Found image in state: ") + image);
                    llmRequestBuilder.contents(List.of(
                            callbackContext.userContent().get(),
                            Content.fromParts(image))
                    );
                    return Maybe.empty();
                })
                .afterModelCallback((callbackContext, llmResponse) -> {
                    llmResponse.content()
                            .flatMap(Content::parts)
                            .stream()
                            .flatMap(List::stream)
                            .filter(part -> part.inlineData().isPresent())
                            .forEach(part -> {
                                callbackContext.state().put("image", part);

                                part.inlineData().ifPresent(blob -> {
                                    // Potentially save the file as a file elsewhere
                                    // byte[] imageBytes = blob.data().get();
                                    // String mimeType = blob.mimeType().get();

                                    BufferedImage image = TerminalImageRenderer.partToImage(part);
                                    if (image != null) {
                                        TerminalImageRenderer.printImage(image);
                                        TerminalImageRenderer.saveImageToFile(image);
                                    }
                                });
                            });
                    return Maybe.empty();
                })
                .build();
    }

    public static void main(String[] args) throws IOException {
//        AdkWebServer.start(new _70_ImageEditor_NanoBanana().getAgent());

        if (args.length > 0) {
            Path path = Path.of(args[0]);
            System.out.println(bold("Loading: ") + blue(path.toString()));
            String mimeType = "image/" + args[0].substring(args[0].lastIndexOf('.') + 1);
            byte[] bytes = Files.readAllBytes(path);
            Part part = Part.fromBytes(bytes, mimeType);

            AgentRunner.runWith(
                    new ImageEditorAgentNanoBanana().getAgent(),
                    Map.of("image", part),
                    Map.of());
        } else {
            AgentRunner.run(new ImageEditorAgentNanoBanana().getAgent());
        }
    }
}