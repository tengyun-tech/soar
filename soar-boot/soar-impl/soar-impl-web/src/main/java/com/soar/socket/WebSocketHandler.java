package com.soar.socket;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.util.Hashtable;
import java.util.Map;

@Component
@Slf4j
public class WebSocketHandler extends TextWebSocketHandler {
    private static final Map<String, WebSocketSession> sessionPool = new Hashtable<>();

    @PostConstruct
    public void init(){
        log.info("WebSocketHandler init...");
    }

    private String getUserId(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri != null) {
            String path = uri.getPath();
            // 假设路径为 /ws/{userId}，例如 /ws/user123
            String[] parts = path.split("/");
            // 获取 userId
            return parts[parts.length - 1];
        }
        return null;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = getUserId(session);
        if (userId != null) {
            log.info("Connected: userId={}", userId);
            //session.sendMessage(new TextMessage(MessageData.build().setType(MessageType.ECHO).setMsg("Welcome, userId: " + userId).toString()));
            sessionPool.put(userId, session);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = getUserId(session);
        if (userId != null) {
            log.info("Disconnected: userId={}", userId);
            sessionPool.remove(userId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();
        log.info("收到消息：{}", payload);
    }

    // 此为广播消息
    public void sendAllMessage(String message) {
        for (WebSocketSession session : sessionPool.values()) {
            log.info("【websocket消息】广播消息: {}", message);
            try {
                session.sendMessage(new TextMessage(message));
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
    }

    // 此为单点消息
    public void sendOneMessage(String userId, String message) {
        WebSocketSession session = sessionPool.get(userId);
        if (session != null) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                log.error(e.getMessage(), e);
            }
        }
    }
}
