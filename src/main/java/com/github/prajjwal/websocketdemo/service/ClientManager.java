/* Created by IntelliJ IDEA.

Author: Prajjwal Pachauri
Date: 04-09-2025
Time: 11:06 am
File: ClientManager.java */
package com.github.prajjwal.websocketdemo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.prajjwal.websocketdemo.model.Message;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class ClientManager {
    private static final Logger logger = Logger.getLogger(ClientManager.class.getName());
    private static ClientManager instance;
    private final ConcurrentHashMap<String, WebSocketSession> clients;
    private final ObjectMapper objectMapper;

    private ClientManager() {
        this.clients = new ConcurrentHashMap<>();
        this.objectMapper = new ObjectMapper();
    }

    public static synchronized ClientManager getInstance() {
        if (instance == null) {
            instance = new ClientManager();
        }
        return instance;
    }

    public void addClient(WebSocketSession session) {
        clients.put(session.getId(), session);
        logger.info("Client added: " + session.getId() + ". Total clients = " + clients.size());
    }

    public void removeClient(String sessionId) {
        clients.remove(sessionId);
        logger.info("Client removed: " + sessionId + ". Total clients = " + clients.size());
    }

    public WebSocketSession getClient(String sessionId) {
        return clients.get(sessionId);
    }

    public int getClientsCount() {
        return clients.size();
    }

    public void sendMessageToAllClients(Message message) {
        String jsonMessage;
        try {
            jsonMessage = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            logger.severe("Error serializing message: " + e.getMessage());
            return;
        }
        clients.values().parallelStream()
                .filter(WebSocketSession::isOpen)
                .forEach(session -> {
                    try {
                        synchronized (session) {
                            if (session.isOpen()) {
                                session.sendMessage(new TextMessage(jsonMessage));
                            }
                        }
                    } catch (IOException e) {
                        logger.severe("Error message sending to client " + session.getId() + " : " + e.getMessage());
                        CompletableFuture.runAsync(() -> removeClient(session.getId()));
//                        removeClient(session.getId());
                    }
                });
    }

    public String[] getAllSessionIds() {
        return clients.keySet().toArray(new String[0]);
    }
}