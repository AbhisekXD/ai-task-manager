# LLM Provider Switching — Ollama ↔ Gemini

## Overview

The app supports two chat providers: local **Ollama** (free, no key) and **Google Gemini**
(cloud, needs an API key). Switching is a single line in `application.yaml` — no code
changes, no rebuild logic.

This relies entirely on Spring AI's own built-in mechanism for selecting between multiple
chat model providers on the classpath: the `spring.ai.model.chat` property. Each provider's
autoconfiguration (`OllamaChatAutoConfiguration`, `GoogleGenAiChatAutoConfiguration`) is
gated by `@ConditionalOnProperty(spring.ai.model.chat=<name>)`, so only one `ChatModel` bean
is ever created — no custom factory/bridging code needed to make that part work.

---

## Switching Providers

Edit `src/main/resources/application.yaml`:

```yaml
spring:
  ai:
    model:
      chat: ollama          # <- change to: google-genai

    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen2.5:0.5b

    google:
      genai:
        api-key: ${GOOGLE_API_KEY:}
        chat:
          options:
            model: gemini-1.5-pro
```

**To use Gemini:**
1. Get a key: https://aistudio.google.com/apikey
2. `export GOOGLE_API_KEY=AIzaSy...`
3. Set `spring.ai.model.chat: google-genai`
4. Restart (`mvn spring-boot:run`)

**To go back to local Ollama:** set `spring.ai.model.chat: ollama` and restart. No key needed.

---

## Code

- `LlmProviderFactory` (`config/LlmProviderFactory.java`) — injects the single active
  `ChatModel` bean plus the active provider name (read straight from
  `spring.ai.model.chat` via `@Value`), for logging in `ChatServiceImpl`.
- `LlmProperties` (`config/LlmProperties.java`) — unrelated to provider switching; holds
  `app.ai.chat-memory.max-messages` and `app.ai.embedding.dimension` (used by RAG later).

There is no factory `switch` statement or manual `ChatModel` construction — Spring AI's
autoconfiguration does that entirely based on the one property above.

---

## Adding a Third Provider Later

1. Add the Spring AI starter to `pom.xml`, e.g. `spring-ai-starter-model-openai`.
2. Add its native config block under `spring.ai.openai.*` in `application.yaml`.
3. Set `spring.ai.model.chat: openai`.

No other code changes required — the same `LlmProviderFactory` picks up whichever
`ChatModel` bean Spring AI activates.
