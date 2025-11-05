# Introduction to Spring AI: Naija JUG Demo

This project is a hands-on demonstration of the core features of the Spring AI framework. It's designed to show how to integrate modern AI and RAG (Retrieval-Augmented Generation) capabilities into a standard Spring Boot application.

The goal is to move beyond simple "Hello, World" examples and show a clean, architecturally-sound approach using a service layer, DTOs (Java Records), and modern Spring abstractions.

## Core Concepts Demonstrated

This demo is built to showcase three key pillars of Spring AI:

1.  **`ChatClient` & `PromptTemplate`:** The fundamental way to interact with an AI. We show how to use the `ChatClient.Builder` to create isolated client instances and how to use `PromptTemplate` to safely inject user data and prevent Prompt Injection.
2.  **Structured Output (`.entity()`):** How to move from simple `String` responses to typesafe Java `record` objects. We demonstrate how Spring AI uses JSON Schema generation and `BeanOutputConverter` (under the hood) to force the AI to return clean, parsable JSON.
3.  **RAG (Retrieval-Augmented Generation):** The complete "open-book exam" pipeline.
    * **ETL (`VectorStoreLoader`):** A `CommandLineRunner` that "Extracts, Transforms, and Loads" a private `.md` file into an in-memory `VectorStore` on startup.
    * **Automation (`RetrievalAugmentationAdvisor`):** Using the AOP-style `Advisor` pattern to intercept `ChatClient` calls, automatically search the `VectorStore`, and augment the prompt—all without cluttering the service layer.

## Tech Stack

* **Java 21**
* **Spring Boot 3.3**
* **Spring AI 1.0.x**
* **AI Model:** Configured for OpenRouter (to use models like Mistral) via the `spring-ai-starter-model-openai` starter.
* **Simple Vector Store:** `spring-ai-vectorstore` for a fast, no-setup demo.
* **Document Reader:** `spring-ai-markdown-document-reader`
* **Maven**

## Setup & Configuration

1.  **Get an API Key:** This project is configured to use **OpenRouter**.
    * Go to [OpenRouter.ai](https://openrouter.ai/).
    * Sign up and get a free API key.

2.  **Configure the Application:**
    * Open `src/main/resources/application.yml`.
    * Paste your API key and set your desired model:

    ```yaml
    spring:
      ai:
        openai:
          api-key: YOUR_OPENROUTER_API_KEY_HERE
          base-url: [https://openrouter.ai/api/v1](https://openrouter.ai/api/v1)
          chat:
            options:
              model: mistralai/mistral-7b-instruct:free
    ```

3.  **Run the Application:**
    * Run the main application class (`NaijajugsApplication.java`) from your IDE.
    * The console will log `Vector Store loaded with X document chunks.` when the RAG system is ready.

## API Endpoints

### 1. Simple Prompt (String Response)

Returns 5 suggested talk titles as a plain string.

* **URL:** `GET http://localhost:8080/suggest-title`
* **Query Param:** `topic` (e.g., `?topic=Kafka`)

### 2. Structured Output (JSON Response)

Returns 5 suggested talk titles as a clean JSON object, demonstrating the `.entity()` converter.

* **URL:** `GET http://localhost:8080/suggest-titles-structured`
* **Query Param:** `topic` (e.g., `?topic=Java`)
* **Example Response:**
    ```json
    {
      "titles": [
        { "title": "Kafka in a Flash" },
        { "title": "..." }
      ]
    }
    ```

### 3. RAG Q&A (RAG-Powered Response)

Answers questions based *only* on the knowledge in the `jug-sessions.md` file.

* **URL:** `GET http://localhost:8080/ask`
* **Query Param:** `question` (e.g., `?question=Who spoke about KeyCloak?`)
* **Test 1 (Data Exists):**
    * **Query:** `?question=What did Samuel Gbenga talk about?`
    * **Response:** (An answer about legacy SOAP services or Java 21)
* **Test 2 (Data Does Not Exist):**
    * **Query:** `?question=What is the capital of Nigeria?`
    * **Response:** (An "I don't know" or "Based on the context..." answer, proving RAG is working)