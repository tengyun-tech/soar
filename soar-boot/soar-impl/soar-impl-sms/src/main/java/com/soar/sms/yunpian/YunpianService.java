package com.soar.sms.yunpian;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.soar.kernel.common.security.SoarSensitiveMasking;
import com.soar.util.HttpUtil;
import com.soar.sms.ISmsService;
import com.soar.sms.SmsResponse;
import com.soar.sms.utils.ListUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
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
public class YunpianService implements ISmsService {
    private static final Logger log = LoggerFactory.getLogger(YunpianService.class);

    //单条发送
    private final String SINGLE_SEND = "https://sms.yunpian.com/v2/sms/single_send.json";
    //批量发送相同内容
    private final String BATCH_SEND = "https://sms.yunpian.com/v2/sms/batch_send.json";
    //指定模板单发
    private final String TPL_SINGLE_SEND = "https://sms.yunpian.com/v2/sms/tpl_single_send.json";
    //指定模板群发
    private final String TPL_BATCH_SEND = "https://sms.yunpian.com/v2/sms/tpl_batch_send.json";
    private final YunpianConfig yunpianConfig;

    public YunpianService(YunpianConfig yunpianConfig) {
        this.yunpianConfig = yunpianConfig;
    }

    @Override
    public boolean sendPhoneCode(String phone, String code) {
        log.info("发送云片短信验证码: phone={}", maskPhoneNumber(phone));
        Map<String, String> data = new HashMap<>();
        data.put("code", code);
        SmsResponse result = this.sendMsg(this.yunpianConfig.getTmpValidCode(), phone, data);
        return result.isSuccess();
    }

    @Override
    public SmsResponse sendMsg(String tplId, String phone, Map<String, String> data) {
        return sendMsg(tplId, phone, (JSONObject) JSON.toJSON(data));
    }

    @Override
    public SmsResponse sendMsg(String tplId, String phone, JSONObject data) {
        log.info("发送云片模板短信: phone={}, tplId={}", maskPhoneNumber(phone), tplId);
        Map<String, String> params = new HashMap<String, String>();
        params.put("apikey", this.yunpianConfig.getApikey());
        params.put("tpl_id", tplId);
        params.put("tpl_value", makeTplValue(data));
        params.put("mobile", phone);
        String result = HttpUtil.postForm(TPL_SINGLE_SEND, params, null);
        return processResult(result);
    }

    @Override
    public SmsResponse sendMsg(String phone, String msg) {
        log.info("发送云片普通短信: phone={}", maskPhoneNumber(phone));
        Map<String, String> params = new HashMap<String, String>();
        params.put("apikey", this.yunpianConfig.getApikey());
        params.put("text", msg);
        params.put("mobile", phone);
        String result = HttpUtil.postForm(SINGLE_SEND, params, null);
        return processResult(result);
    }

    @Override
    public List<SmsResponse> sendBatchMsg(String tplId, List<String> phones, List<Map<String, String>> data) {
        return sendBatchMsg(tplId, phones, (JSONArray) JSONArray.toJSON(data));
    }

    @Override
    public List<SmsResponse> sendBatchMsg(String tplId, List<String> phones, JSONArray data) {
        String phoneStr = ListUtil.join(phones, ",");
        log.info("批量发送云片模板短信: phones={}, tplId={}", maskPhoneNumbers(phones), tplId);
        Map<String, String> params = new HashMap<String, String>();
        params.put("apikey", this.yunpianConfig.getApikey());
        params.put("tpl_id", tplId);
        params.put("tpl_value", makeTplValue(data.getJSONObject(0)));
        params.put("mobile", phoneStr);
        String result = HttpUtil.postForm(TPL_SINGLE_SEND, params, null);
        return processBatchResult(result);
    }

    @Override
    public List<SmsResponse> sendBatchMsg(List<String> phones, String msg) {
        String phoneStr = ListUtil.join(phones, ",");
        log.info("批量发送云片普通短信: phones={}", maskPhoneNumbers(phones));
        Map<String, String> params = new HashMap<String, String>();
        params.put("apikey", this.yunpianConfig.getApikey());
        params.put("text", msg);
        params.put("mobile", phoneStr);
        String result = HttpUtil.postForm(SINGLE_SEND, params, null);
        return processBatchResult(result);
    }

    private List<SmsResponse> processBatchResult(String result){
        JSONArray arr = JSONArray.parseArray(result);
        List<SmsResponse> list = new ArrayList<>();
        if(arr!=null && arr.size()>0){
            for(int i=0;i<arr.size();i++){
                JSONObject json = arr.getJSONObject(i);
                SmsResponse item = SmsResponse.build().setCode(json.getString("code"))
                        .setMsg(json.getString("msg"))
                        .setCount(json.getInteger("count"))
                        .setFee(json.getDouble("fee"))
                        .setUnit(json.getString("unit"))
                        .setMobile(json.getString("mobile"))
                        .setBizId(json.getString("sid"));
                list.add(item);
            }
        }
        return list;
    }

    private SmsResponse processResult(String result) {
        JSONObject json = JSONObject.parseObject(result);
        return SmsResponse.build().setCode(json.getString("code"))
                .setMsg(json.getString("msg"))
                .setCount(json.getInteger("count"))
                .setFee(json.getDouble("fee"))
                .setUnit(json.getString("unit"))
                .setMobile(json.getString("mobile"))
                .setBizId(json.getString("sid"));
    }

    private String makeTplValue(JSONObject param) {
        String tplValue = "";
        try {
            for (String key : param.keySet()) {
                tplValue += (URLEncoder.encode(key, "utf-8") + "=" + URLEncoder.encode(param.getString(key), "utf-8") + "&");
            }
            if (tplValue.endsWith("&")) {
                tplValue = tplValue.substring(0, tplValue.length() - 1);
            }
        } catch (Exception e) {
            log.warn("构造云片模板参数失败: keys={}", param.keySet(), e);
        }
        return tplValue;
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
}
