package com.soar.sms;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.soar.sms.exception.UnsupportMethodException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DefaultSmsService implements ISmsService{
    @Override
    public boolean sendPhoneCode(String phone, String code) {
        return false;
    }

    @Override
    public SmsResponse sendMsg(String templateId, String phone, Map<String, String> data) {
        return null;
    }

    @Override
    public SmsResponse sendMsg(String templateId, String phone, JSONObject data) {
        return null;
    }

    @Override
    public SmsResponse sendMsg(String phone, String msg) throws UnsupportMethodException {
        return null;
    }

    @Override
    public List<SmsResponse> sendBatchMsg(String templateId, List<String> phones, List<Map<String, String>> datas) {
        return null;
    }

    @Override
    public List<SmsResponse> sendBatchMsg(String templateId, List<String> phones, JSONArray datas) {
        return null;
    }

    @Override
    public List<SmsResponse> sendBatchMsg(List<String> phones, String msg) throws UnsupportMethodException {
        return null;
    }
}
