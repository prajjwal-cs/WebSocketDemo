/* Created by IntelliJ IDEA.

Author: Prajjwal Pachauri
Date: 04-09-2025
Time: 11:03 am
File: ChatWebSocketHandler.java */
package com.github.prajjwal.websocketdemo.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.prajjwal.websocketdemo.model.Message;
import com.github.prajjwal.websocketdemo.service.ClientManager;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

public class ChatWebSocketHandler implements WebSocketHandler {

    private static final Logger logger = Logger.getLogger(ChatWebSocketHandler.class.getName());
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ClientManager clientManager = ClientManager.getInstance();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        logger.info("Client connected: " + session.getId());
        clientManager.addClient(session);

        Message welcomeMessage = new Message(
                "SYSTEM",
                "Connected to WebSocket server. Session Id: " + session.getId(),
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
        sendMessage(session, welcomeMessage);

        Message notification = new Message(
                "SERVER",
                "Client: " + session.getId() + " joined. Total clients: " + clientManager.getClientsCount(),
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
        clientManager.sendMessageToAllClients(notification);
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        try {
            String payload = message.getPayload().toString();
            logger.info("");
            Message recievedMessage = objectMapper.readValue(payload, Message.class);
            recievedMessage.setTimeStamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            recievedMessage.setSessionId(session.getId());

            clientManager.sendMessageToAllClients(recievedMessage);

        } catch (JsonProcessingException e) {
            logger.severe("Error handling message " + e.getMessage());

            Message errorMessage = new Message(
                    "SERVER",
                    "Error proccessing message: " + e.getMessage(),
                    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            );
            sendMessage(session, errorMessage);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        logger.severe("Transport error for the session: " + session.getId() + " : " + exception.getMessage());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        logger.info("Client disconnected: " + session.getId() + ", status: " + closeStatus);
        clientManager.removeClient(session.getId());

        Message disconnectionMessage = new Message(
                "SERVER",
                "Client: " + session.getId() + " lest the chat. Total clients: " + clientManager.getClientsCount(),
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
        clientManager.sendMessageToAllClients(disconnectionMessage);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    private void sendMessage(WebSocketSession session, Message message) throws IOException {
        if (session.isOpen()) {
            String jsonMessage = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(jsonMessage));
        }
    }
}