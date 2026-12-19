package com.soar.gpt.controller;

import com.alibaba.fastjson.JSONObject;
import com.soar.common.model.TypedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gpt/guide")
@RequiredArgsConstructor
@Slf4j
public class GuideController {

    @GetMapping("info")
    public TypedResult<JSONObject> info() {
        JSONObject info = new JSONObject();
        info.put("topic", "[]");
        info.put("guess", "[]");
        info.put("welcome", "Hi，我是你的智能小助手，快来和我聊天吧？");
        return TypedResult.success(info);
    }
}
