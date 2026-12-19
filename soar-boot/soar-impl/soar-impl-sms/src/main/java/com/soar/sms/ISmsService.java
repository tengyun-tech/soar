package com.soar.sms;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.soar.sms.exception.UnsupportMethodException;

import java.util.List;
import java.util.Map;

/**
 * 接口功能说明 (ISmsService) 的接口
 *
 * @author apple
 * @date 2022/7/2 13:49
 */
public interface ISmsService {
    /**
     * 发送手机验证码
     *
     * @param phone
     * @param code
     * @return java.lang.String
     * @author apple
     * @date 2022/7/2 13:57
     */
    boolean sendPhoneCode(String phone, String code);
    /**
     * 通过模版发送短信
     *
     * @param templateId
     * @param phone
     * @param data
     * @return java.lang.String
     * @author apple
     * @date 2022/7/2 13:57
     */
    SmsResponse sendMsg(String templateId,String phone, Map<String,String> data);
    /**
     * 通过模版发送短信
     *
     * @param templateId
     * @param phone
     * @param data
     * @return java.lang.String
     * @author apple
     * @date 2022/7/2 13:57
     */
    SmsResponse sendMsg(String templateId,String phone, JSONObject data);
    /**
     * 通过内容发送短信
     *
     * @param phone
     * @param msg
     * @return java.lang.String
     * @author apple
     * @date 2022/7/2 13:57
     */
    SmsResponse sendMsg(String phone, String msg) throws UnsupportMethodException;

    /**
     * 通过模版批量发送短信
     *
     * @param templateId
     * @param phones
     * @param datas
     * @return java.lang.String
     * @author apple
     * @date 2022/7/2 13:57
     */
    List<SmsResponse> sendBatchMsg(String templateId, List<String> phones, List<Map<String,String>> datas);
    List<SmsResponse> sendBatchMsg(String templateId, List<String> phones, JSONArray datas);
    /**
     * 通过内容批量发送短信
     *
     * @param phones
     * @param msg
     * @return java.lang.String
     * @author apple
     * @date 2022/7/2 13:57
     */
    List<SmsResponse> sendBatchMsg(List<String> phones, String msg) throws UnsupportMethodException;
}
