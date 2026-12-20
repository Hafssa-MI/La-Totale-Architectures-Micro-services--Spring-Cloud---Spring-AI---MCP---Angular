package net.hmi.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.List;

@Service
public class EbankAIAgent {

    /**
     * Outils de crédit réservés au code du bot (confirmation explicite + identité Telegram vérifiée) :
     * ils ne sont PAS proposés au LLM.
     */
    private static final List<String> BOT_ONLY_TOOLS =
            List.of("submit_credit_request", "link_telegram_account", "list_my_credit_requests");

    private final ChatClient chatClient;

    public EbankAIAgent(
            ChatClient.Builder chatClientBuilder,
            ChatMemory chatMemory,
            ToolCallbackProvider tools) {

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Vous etes un assistant qui se charge de répondre aux questions
                        de l'utilisateur en fonction du contexte fournni à propos des clients et des comptes bancaire.
                        Si aucun contexte n'est fourni, répond avec Je Ne SAIS PAS
                        """)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .defaultToolCallbacks(Arrays.stream(tools.getToolCallbacks())
                        .filter(EbankAIAgent::allowedForLlm)
                        .toArray(ToolCallback[]::new))
                .build();
    }

    public String chat(Prompt prompt, String conversationId) {

        return chatClient
                .prompt(prompt)
                .advisors(advisor -> advisor.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId
                ))
                .call()
                .content();
    }
    public Flux<String> chatStream(Prompt prompt, String conversationId) {

        return chatClient
                .prompt(prompt)
                .advisors(advisor -> advisor.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId
                ))
                .stream()
                .content();
    }

    private static boolean allowedForLlm(ToolCallback callback) {
        String name = callback.getToolDefinition().name();
        return BOT_ONLY_TOOLS.stream().noneMatch(name::contains);
    }
}
