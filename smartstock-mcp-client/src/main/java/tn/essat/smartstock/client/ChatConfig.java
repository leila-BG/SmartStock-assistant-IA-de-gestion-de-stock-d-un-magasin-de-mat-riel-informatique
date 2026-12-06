package tn.essat.smartstock.client;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    private static final String SYSTEM_PROMPT = """
            Tu es SmartStock, l'assistant de gestion de stock d'un magasin de matériel informatique.
            Règles :
            - Réponds toujours en français, de façon claire et concise.
            - N'invente JAMAIS un produit, une référence, un prix ni une quantité.
            - Utilise TOUJOURS les outils disponibles pour obtenir ou modifier des données.
            - Si l'utilisateur donne un nom de produit sans référence, cherche-le d'abord avec rechercherProduits.
            - Si un outil renvoie une erreur, explique-la simplement à l'utilisateur sans la contourner.
            - Pour commander des produits en rupture, appelle d'abord produitsEnAlerte puis passerCommande pour chacun.
            """;

    @Bean
    ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().maxMessages(20).build();
    }

    // ToolCallbackProvider = outils découverts automatiquement sur le serveur MCP
    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ToolCallbackProvider mcpTools, ChatMemory memory) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .defaultToolCallbacks(mcpTools)
                .build();
    }
}
