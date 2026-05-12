package com.spring.ollama.controller;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.spring.ollama.configurations.ChatMemoryStore;

@RestController
@RequestMapping
public class ChatController {
	
	private ChatClient chatClient;
	 private final ChatMemoryStore chatMemoryStore;
	
	public ChatController(ChatClient.Builder builder , ChatMemoryStore chatMemoryStoree )
	{
		this.chatClient = builder.build();
		   this.chatMemoryStore = chatMemoryStoree;
	} 
 	
	/*
	 * This is normal APi where we are just set up the ollama in our system locally 
	 * and i ahve writen a Api where it will talk to open AI and give response
	 */
	@GetMapping("/chat")
	public ResponseEntity<String> chat(@RequestParam(value="query") String query)
	{
		String response = this.chatClient.prompt(query).call().content();
		return ResponseEntity.ok(response);
		
	}
	
	/*
	 * this Api is created because we have to store the previous conversion
	 *  of the user in memory so we are using in memory storage so after some times
	 *   we will use database like posgresql and then vector db etc
	 */
	 @GetMapping("/chat-memory")
	    public ResponseEntity<String> chat(
	            @RequestParam String query,
	            @RequestParam String conversationId
	    ) {

	        // 1. Get past messages
	        List<String> history = chatMemoryStore.getConversation(conversationId);

	        // 2. Build full prompt
	        StringBuilder fullPrompt = new StringBuilder();

	        for (String msg : history) {
	            fullPrompt.append(msg).append("\n");
	        }

	        fullPrompt.append("User: ").append(query);

	        // 3. Call AI
	        String response = chatClient.prompt(fullPrompt.toString())
	                .call()
	                .content();

	        // 4. Save conversation
	        chatMemoryStore.addMessage(conversationId, "User: " + query);
	        chatMemoryStore.addMessage(conversationId, "AI: " + response);

	        return ResponseEntity.ok(response);
	    }
	
}
