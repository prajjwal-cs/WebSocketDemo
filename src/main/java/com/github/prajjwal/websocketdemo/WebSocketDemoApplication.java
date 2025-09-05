package com.github.prajjwal.websocketdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WebSocketDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebSocketDemoApplication.class, args);
        System.out.println("WebSocket Server started on port 8080");
        System.out.println("WebSocket endpoint: ws://localhost:8080/chat");
    }

}
