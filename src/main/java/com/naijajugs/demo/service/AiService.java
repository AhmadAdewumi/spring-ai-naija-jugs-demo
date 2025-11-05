package com.naijajugs.demo.service;

import com.naijajugs.demo.pojos.SuggestedTitles;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AiService {
    /**
     * -- ChatClient handles communication with the AI model.
     * -- the Builder lets us configure it (e.g., defaultSystem, advisors, etc.).
     */
    private final ChatClient chatClient;

    public AiService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .build();
    }

    /**
     * -- Simple text-based example
     * -- Demonstrates a one-line call to the AI model that returns plain text.
     */
    public String getJoke() {
        return chatClient.prompt("Tell me a joke about Java").call().content();
    }


    /**
     * -- Template-based prompting.
     * -- PromptTemplate lets us safely insert dynamic user input into prompts,
     * -- just like prepared statements prevent SQL injection.
     */
    public String getSuggestedTitles(String topic) {
        String templateString = """
                You are helping a speaker prepare for a Naija JUG (Java User Group) session.
                Suggest 5 short, catchy, and creative lightning talk titles about the topic: {topic}.
                Each title should sound engaging to experienced Java developers.
                """;

        PromptTemplate promptTemplate = new PromptTemplate(templateString);

        Prompt prompt = promptTemplate.create(Map.of("topic", topic));

        return chatClient.prompt(prompt).call().content();
    }

    //-- MANUAL WAY--

    /**
     * -- all this time, we have been getting back String, but in our daily work, we will actually be dealing with objects or structured response,
     * -- We will surely need structured response most of the times, e.g JSON, Java Object.
     * -- Spring gives us an API for that called the StructuredOutputConverter, The conversion process have 2 main stages.
     * -- 1. Before calling the model, the Converter adds instructions to the prompt so that the model generates the response in the desired format.
     * -- 2. Afterward, the converter takes the raw text output from the model and parses/maps it into an instance of the specified Java type
     * -- Key Structured Output Converter include:
     * -ListOutputConverter: Converts the AI response into a list of items (such as strings or numbers).
     * -MapOutputConverter: Transforms the response into a map of key-value pairs.
     * -BeanOutputConverter: Maps the response to a custom Java class or record (POJO in short).
     */
    public SuggestedTitles getSuggestedTitlesStructured(String topic) {
        //-- This implementation is designed to bind the LLM output to a custom Java class, record, or POJO
        BeanOutputConverter<SuggestedTitles> converter = new BeanOutputConverter<>(SuggestedTitles.class);

        // This getFormat automatically generates a instruction for the model, explaining to it how the output should be formatted to map our
        //... java class, the getFormat() method tells the LLM exactly what structure to return
        String formatInstructions = converter.getFormat();

        //-- as we can see her, we have 2 placeholders, one for the actual topic and one for the format instructions,
        //-- SpringAI automatically handles the latter for us, so out prompt is injected with both the topic and the format we are expecting
        String templateString = """
                Suggest 5 creative lightning talk titles for a Naija JUG session about {topic}.
                {format}
                """;
        PromptTemplate promptTemplate = new PromptTemplate(templateString);

        Prompt prompt = promptTemplate.create(
                Map.of(
                        "topic", topic,
                        "format", formatInstructions
                )
        );

        String aiResponse = chatClient.prompt(prompt).call().content();

        // and finally, we use the converter's convert() method, which uses an object mapper behind the scene for deserialization
        return converter.convert(aiResponse);
    }

    //-- Better way

    /**
     * -- Structured output (simplified approach).
     * -- Same idea as above, but Spring handles conversion automatically.
     * -- We just specify the output type (SuggestedTitles.class) and it handles parsing.
     */
    public SuggestedTitles getSuggestedTitlesStructuredBetterWay(String topic) {
        return chatClient.prompt()
                .user(
                        userSpec -> userSpec
                                .text("""
                                        Suggest 5 creative lightning talk titles for a Naija JUG session about {topic}.
                                        """
                                )
                                .param("topic", topic)
                )
                .call()
                .entity(SuggestedTitles.class); //-- parses the response to the object type we want
    }
}
