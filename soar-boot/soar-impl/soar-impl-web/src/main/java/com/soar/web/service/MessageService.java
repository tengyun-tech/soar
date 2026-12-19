package com.soar.web.service;

import com.soar.socket.WebSocketHandler;
import com.soar.socket.domain.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final WebSocketHandler webSocketHandler;

    /**
     * 发送消息，通知到前台界面
     *
     * @param message 消息
     * @author Tengyun Tech
     * @date 2024/8/2 09:35
     */
    public void sendMsg(WebSocketMessage message) {
        if (message.getReceivers() != null && !message.getReceivers().isEmpty()) {
            for (String item : message.getReceivers()) {
                webSocketHandler.sendOneMessage(item,
                        message.getData() == null ? "" : message.getData().toString());
            }
        } else {
            webSocketHandler.sendAllMessage(message.getData() == null ? "" : message.getData().toString());
        }
    }
}
