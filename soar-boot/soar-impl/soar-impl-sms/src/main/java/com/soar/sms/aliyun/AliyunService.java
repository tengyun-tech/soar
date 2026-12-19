package com.soar.sms.aliyun;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendBatchSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendBatchSmsResponse;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.profile.DefaultProfile;
import com.soar.kernel.common.security.SoarSensitiveMasking;
import com.soar.sms.ISmsService;
import com.soar.sms.SmsResponse;
import com.soar.sms.exception.UnsupportMethodException;
import com.soar.sms.utils.ListUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 云片网 (YunpianService) 的实现类
 *
 * @author apple
 * @date 2022/7/2 13:53
 */
@Service
public class AliyunService implements ISmsService {
    private static final Logger log = LoggerFactory.getLogger(AliyunService.class);

    private final AliyunConfig aliyunConfig;
    private IAcsClient client;

    public AliyunService(AliyunConfig aliyunConfig) {
        this.aliyunConfig = aliyunConfig;
        DefaultProfile profile = DefaultProfile.getProfile(aliyunConfig.getRegion(), aliyunConfig.getAccessKey(), aliyunConfig.getSecret());
        client = new DefaultAcsClient(profile);
    }

    @Override
    public boolean sendPhoneCode(String phone, String code) {
        log.info("发送阿里云短信验证码: phone={}", maskPhoneNumber(phone));
        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(phone);
        request.setSignName(this.aliyunConfig.getSignName());
        request.setTemplateCode(this.aliyunConfig.getTmpValidCode());
        request.setTemplateParam("{\"code\":" + code + "}");

        try {
            SendSmsResponse response = client.getAcsResponse(request);
            return "OK".equals(response.getCode());
        } catch (Exception e) {
            log.warn("发送阿里云短信验证码失败: phone={}", maskPhoneNumber(phone), e);
        }
        return false;
    }

    @Override
    public SmsResponse sendMsg(String tplId, String phone, Map<String, String> data) {
        return sendMsg(tplId, phone, (JSONObject) JSONObject.toJSON(data));
    }

    @Override
    public SmsResponse sendMsg(String tplId, String phone, JSONObject data) {
        log.info("发送阿里云模板短信: phone={}, tplId={}", maskPhoneNumber(phone), tplId);
        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(phone);
        request.setSignName(this.aliyunConfig.getSignName());
        request.setTemplateCode(tplId);
        request.setTemplateParam(data.toString());

        try {
            SendSmsResponse response = client.getAcsResponse(request);
            return processResult(response);
        } catch (Exception e) {
            log.warn("发送阿里云模板短信失败: phone={}, tplId={}", maskPhoneNumber(phone), tplId, e);
        }
        return null;
    }

    @Override
    public SmsResponse sendMsg(String phone, String msg) throws UnsupportMethodException {
        throw new UnsupportMethodException("不支持无模版的方式发送短信");
    }

    @Override
    public List<SmsResponse> sendBatchMsg(String tplId, List<String> phones, List<Map<String, String>> datas) {
        return sendBatchMsg(tplId, phones, (JSONArray) JSONArray.toJSON(datas));
    }

    public List<SmsResponse> sendBatchMsg(String tplId, List<String> phones, JSONArray datas) {
        log.info("批量发送阿里云模板短信: phones={}, tplId={}", maskPhoneNumbers(phones), tplId);
        SendBatchSmsRequest request = new SendBatchSmsRequest();
        request.setPhoneNumberJson(ListUtil.toJSONArray(phones).toString());
        request.setSignNameJson(ListUtil.asJSONArray(this.aliyunConfig.getSignName(), phones.size()).toString());
        request.setTemplateCode(tplId);
        request.setTemplateParamJson(datas.toString());

        try {
            SendBatchSmsResponse response = client.getAcsResponse(request);
            return processBatchResult(response);
        } catch (Exception e) {
            log.warn("批量发送阿里云模板短信失败: phones={}, tplId={}", maskPhoneNumbers(phones), tplId, e);
        }
        return null;
    }

    private String maskPhoneNumber(String phone) {
        return SoarSensitiveMasking.maskPhoneNumber(phone);
    }

    private String maskPhoneNumbers(List<String> phones) {
        if (phones == null || phones.isEmpty()) {
            return "";
        }
        return phones.stream()
                .map(this::maskPhoneNumber)
                .collect(Collectors.joining(","));
    }

    private List<SmsResponse> processBatchResult(SendBatchSmsResponse response){
        SmsResponse resp = SmsResponse.build().setCode(response.getCode())
                .setMsg(response.getMessage())
                .setBizId(response.getBizId())
                .setRequestId(response.getRequestId());
        return Arrays.asList(resp);
    }

    private SmsResponse processResult(SendSmsResponse response) {
        return SmsResponse.build().setCode(response.getCode())
                .setMsg(response.getMessage())
                .setBizId(response.getBizId())
                .setRequestId(response.getRequestId());
    }

    @Override
    public List<SmsResponse> sendBatchMsg(List<String> phone, String msg) throws UnsupportMethodException {
        throw new UnsupportMethodException("不支持无模版的方式发送短信");
    }
}
