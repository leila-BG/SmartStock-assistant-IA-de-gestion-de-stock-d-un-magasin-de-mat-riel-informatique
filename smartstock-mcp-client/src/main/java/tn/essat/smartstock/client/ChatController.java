package tn.essat.smartstock.client;

import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ChatController {

    public record ChatRequest(String message, String conversationId) {}

    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient) { this.chatClient = chatClient; }

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody ChatRequest req) {
        String id = (req.conversationId() == null || req.conversationId().isBlank()) ? "default" : req.conversationId();
        String reponse = chatClient.prompt()
                .user(req.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                .call()
                .content();
        return Map.of("conversationId", id, "reponse", reponse);
    }
}
