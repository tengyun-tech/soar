package com.soar.sms.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.sms.ISmsService;
import com.soar.sms.SmsResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SmsControllerTest {

    private final ISmsService smsService = mock(ISmsService.class);

    @Test
    void sendUsesTypedResponse() {
        SmsResponse response = SmsResponse.build().setCode("0").setMsg("ok").setMobile("13800138000");
        when(smsService.sendMsg("tpl-1", "13800138000", json("name", "Alice"))).thenReturn(response);

        SmsController controller = new SmsController(smsService);
        JSONObject request = new JSONObject();
        request.put("tplId", "tpl-1");
        request.put("phone", "13800138000");
        request.put("data", json("name", "Alice"));

        TypedResult<SmsResponse> result = controller.send(request);

        assertThat(result.getCode()).isZero();
        assertThat(result.getData()).isEqualTo(response);
    }

    @Test
    void sendBatchCoversValidationAndSuccess() {
        SmsResponse first = SmsResponse.build().setCode("0").setMsg("ok").setMobile("13800138000");
        SmsResponse second = SmsResponse.build().setCode("0").setMsg("ok").setMobile("13800138001");
        when(smsService.sendBatchMsg("tpl-1", List.of("13800138000", "13800138001"), datas("Alice", "Bob")))
                .thenReturn(List.of(first, second));

        SmsController controller = new SmsController(smsService);

        JSONObject emptyPhones = new JSONObject();
        emptyPhones.put("tplId", "tpl-1");
        TypedResult<List<SmsResponse>> missingPhone = controller.sendBatch(emptyPhones);

        JSONObject mismatch = new JSONObject();
        mismatch.put("tplId", "tpl-1");
        mismatch.put("phones", phones("13800138000"));
        mismatch.put("datas", datas("Alice", "Bob"));
        TypedResult<List<SmsResponse>> invalidSize = controller.sendBatch(mismatch);

        JSONObject successReq = new JSONObject();
        successReq.put("tplId", "tpl-1");
        successReq.put("phones", phones("13800138000", "13800138001"));
        successReq.put("datas", datas("Alice", "Bob"));
        TypedResult<List<SmsResponse>> success = controller.sendBatch(successReq);

        assertThat(missingPhone.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(missingPhone.getMsg()).isEqualTo("手机号码不能为空");
        assertThat(missingPhone.getData()).isNull();

        assertThat(invalidSize.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(invalidSize.getMsg()).isEqualTo("手机号数量与数据不匹配");
        assertThat(invalidSize.getData()).isNull();

        assertThat(success.getCode()).isZero();
        assertThat(success.getData()).containsExactly(first, second);
    }

    private JSONObject json(String key, String value) {
        JSONObject object = new JSONObject();
        object.put(key, value);
        return object;
    }

    private JSONArray phones(String... numbers) {
        JSONArray array = new JSONArray();
        for (String number : numbers) {
            array.add(number);
        }
        return array;
    }

    private JSONArray datas(String... names) {
        JSONArray array = new JSONArray();
        for (String name : names) {
            array.add(json("name", name));
        }
        return array;
    }
}
