package com.soar.gpt.controller;

import com.soar.common.model.TypedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gpt/conversation")
@RequiredArgsConstructor
@Slf4j
public class ConversationController {

    @GetMapping("detail/list")
    public TypedResult<Void> details(String conversationId) {
        return TypedResult.success((Void) null);
    }

    @PostMapping("detail/add")
    public TypedResult<Void> addConversationDetail(String conversationId, String userId, String role, String content) {
        return TypedResult.success((Void) null);
    }
}
