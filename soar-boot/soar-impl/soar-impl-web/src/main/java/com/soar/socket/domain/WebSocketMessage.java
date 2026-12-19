package com.soar.socket.domain;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data(staticConstructor = "build")
@Accessors(chain = true, makeFinal = true)
public class WebSocketMessage {
    private List<String> receivers;
    private MessageData data;
    public WebSocketMessage addReceiver(String receiver) {
        if (receivers == null) {
            receivers = new ArrayList<>();
        }
        receivers.add(receiver);
        return this;
    }
}
