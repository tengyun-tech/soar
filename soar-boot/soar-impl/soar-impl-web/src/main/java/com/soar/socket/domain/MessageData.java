package com.soar.socket.domain;

import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.experimental.Accessors;

@Data(staticConstructor = "build")
@Accessors(chain = true, makeFinal = true)
public class MessageData {
    private MessageType type;
    private String code;
    private String msg;
    private String sender;
    private Object data;

    public String toString(){
        return JSON.toJSONString(this);
    }
}