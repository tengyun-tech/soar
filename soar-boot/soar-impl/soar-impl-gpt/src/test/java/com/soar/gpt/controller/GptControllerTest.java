package com.soar.gpt.controller;

import com.alibaba.fastjson.JSONObject;
import com.soar.common.model.TypedResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GptControllerTest {

    @Test
    void guideInfoUsesTypedResponse() {
        GuideController controller = new GuideController();

        TypedResult<JSONObject> result = controller.info();

        assertThat(result.getCode()).isZero();
        assertThat(result.getData().getString("topic")).isEqualTo("[]");
        assertThat(result.getData().getString("guess")).isEqualTo("[]");
        assertThat(result.getData().getString("welcome")).contains("智能小助手");
    }

    @Test
    void conversationEndpointsUseTypedVoidResponses() {
        ConversationController controller = new ConversationController();

        TypedResult<Void> details = controller.details("conv-1");
        TypedResult<Void> add = controller.addConversationDetail("conv-1", "u-1", "user", "hello");

        assertThat(details.getCode()).isZero();
        assertThat(details.getData()).isNull();

        assertThat(add.getCode()).isZero();
        assertThat(add.getData()).isNull();
    }
}
