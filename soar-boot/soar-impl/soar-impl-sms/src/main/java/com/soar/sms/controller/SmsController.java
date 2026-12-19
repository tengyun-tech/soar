package com.soar.sms.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.sms.ISmsService;
import com.soar.sms.SmsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/system/sms")
@Tag(name = "短信服务")
public class SmsController {
    private final ISmsService smsService;

    @Operation(summary = "发送短信")
    @PostMapping("/send")
    public TypedResult<SmsResponse> send(@RequestBody JSONObject req) {
        String tplId = req.getString("tplId");
        String phone = req.getString("phone");
        JSONObject data = req.getJSONObject("data");
        SmsResponse response = smsService.sendMsg(tplId, phone, data);
        return TypedResult.success(response);
    }

    @Operation(summary = "发送短信")
    @PostMapping("/sendbatch")
    public TypedResult<List<SmsResponse>> sendBatch(@RequestBody JSONObject req) {
        String tplId = req.getString("tplId");
        JSONArray phones = req.getJSONArray("phones");
        JSONArray data = req.getJSONArray("datas");
        if (phones == null || phones.size() == 0) {
            return TypedResult.error(ErrorCode.ERROR, "手机号码不能为空", null);
        }
        if (data != null && data.size() > 0 && data.size() != phones.size()) {
            return TypedResult.error(ErrorCode.ERROR, "手机号数量与数据不匹配", null);
        }

        List<String> phone_list = new ArrayList<>();
        for (int i = 0; i < phones.size(); i++) {
            phone_list.add(phones.getString(i));
        }
        List<SmsResponse> responses = smsService.sendBatchMsg(tplId, phone_list, data);
        return TypedResult.success(responses);
    }
}
