/* Created by IntelliJ IDEA.

Author: Prajjwal Pachauri
Date: 04-09-2025
Time: 11:06 am
File: WebSocketController.java */
package com.github.prajjwal.websocketdemo.controller;


import com.github.prajjwal.websocketdemo.model.Message;
import com.github.prajjwal.websocketdemo.service.ClientManager;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestController("/api")
@CrossOrigin(origins = "*")
public class WebSocketController {
    private final ClientManager clientManager = ClientManager.getInstance();

    @GetMapping("/status")
    public Map<String, Object> getServerStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "running");
        status.put("connectedClients", clientManager.getClientsCount());
        status.put("sessionIds", clientManager.getAllSessionIds());
        status.put("endpoint", "ws://localhost:8080/chat");
        return status;
    }

    @PostMapping("/comms")
    public Map<String, String> sendMessage(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        String sender = request.getOrDefault("sender", "SERVER");

        if (content != null && !content.trim().isEmpty()) {
            Message message = new Message(
                    sender,
                    content,
                    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            );
            clientManager.sendMessageToAllClients(message);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "message sends to " + clientManager.getClientsCount() + " clients.");
            return response;
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Content can not be empty");
            return response;
        }
    }
}