/* Created by IntelliJ IDEA.

Author: Prajjwal Pachauri
Date: 03-09-2025
Time: 12:17 pm
File: WebSocketConfig.java */
package com.github.prajjwal.websocketdemo.config;

import com.github.prajjwal.websocketdemo.handler.ChatWebSocketHandler;
import lombok.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Override
    public void registerWebSocketHandlers(@NonNull WebSocketHandlerRegistry registry) {
        registry.addHandler(new ChatWebSocketHandler(), "/chat")
                .setAllowedOrigins("*");
    }
}