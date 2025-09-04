/* Created by IntelliJ IDEA.

Author: Prajjwal Pachauri
Date: 04-09-2025
Time: 11:06 am
File: Message.java */
package com.github.prajjwal.websocketdemo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Message {

    @JsonProperty("sender")
    private String sender;
    @JsonProperty("content")
    private String content;
    @JsonProperty("timestamp")
    private String timeStamp;
    @JsonProperty("sessionId")
    private String sessionId;

    public Message(){

    }

    public Message(String sender, String content, String timeStamp) {
        this.sender = sender;
        this.content = content;
        this.timeStamp = timeStamp;
    }

    @Override
    public String toString() {
        return "Message{" +
                "sender='" + sender + '\'' +
                ", content='" + content + '\'' +
                ", timeStamp='" + timeStamp + '\'' +
                ", sessionId='" + sessionId + '\'' +
                '}';
    }
}