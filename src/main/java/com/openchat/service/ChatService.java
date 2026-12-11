package com.openchat.service;

import org.springframework.stereotype.Service;

@Service
public class ChatService {

    public String generateReply(String message) {

        String reply = "You said: " + message;

        return reply;
    }
}