package com.example.springbootai.controller;

import com.example.springbootai.common.Result;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatClient chatClient;

    @Autowired
    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/chat")
    public Result  chat(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            String response = chatClient.prompt()
                    .user(message)
                    .call()
                    .content();
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("聊天失败: " + e.getMessage());
        }
    }

}