package com.spring.ollama.configurations;

import java.util.*;

import org.springframework.stereotype.Component;

@Component
public class ChatMemoryStore {

    private final Map<String, List<String>> memory = new HashMap<>();

    public List<String> getConversation(String conversationId) {
        return memory.computeIfAbsent(conversationId, k -> new ArrayList<>());
    }

    public void addMessage(String conversationId, String message) {
        memory.computeIfAbsent(conversationId, k -> new ArrayList<>()).add(message);
    }
}