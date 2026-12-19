package com.soar.util;

import com.alibaba.fastjson.JSONObject;
import com.soar.util.servlet.IpUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 获取ip真实地址类
 *
 * @author apple
 * @date 2022/03/23
 */
public class AddressUtils {
    private static final Logger log = LoggerFactory.getLogger(AddressUtils.class);

    public static final String IP_URL = "http://ip.taobao.com/outGetIpInfo";

    public static final String FAIL_ADDRESS = "XX XX";

    public static String getRealAddress(String ip) {
        String address = FAIL_ADDRESS;
        if (IpUtils.internalIp(ip)) {
            return "内网IP";
        }
        address = getRealAddressByLocal(ip);
        if (StringUtils.equals(FAIL_ADDRESS, address)) {
            //表示本地方式获取地址失败
            address = getRealAddressByIP(ip);
            if (StringUtils.equals(FAIL_ADDRESS, address)) {
                //表示通过网络获取地址也失败了,再获取一次，因为taobao地址经常502
                address = getRealAddressByIP(ip);
            }
        }

        return address;
    }


    /**
     * 根据请求taobao ip接口获取ip真实地址
     *
     * @param ip ip地址
     * @return 真实地址
     */
    public static String getRealAddressByIP(String ip) {
        String address = FAIL_ADDRESS;

        String rspStr = HttpUtil.get(IP_URL+ "?accessKey=alibaba-inc&ip=" + ip);
        if (StringUtils.isEmpty(rspStr)) {
            log.error("获取地理位置异常 {}", ip);
            return address;
        }
        JSONObject obj = JSONObject.parseObject(rspStr);
        JSONObject data = obj.getObject("data", JSONObject.class);
        String region = data.getString("region");
        String city = data.getString("city");
        address = region + " " + city;
        return address;
    }

    /**
     * 根据本地ip库获取ip真实地址
     *
     * @param ip ip地址
     * @return 真实地址
     */
    public static String getRealAddressByLocal(String ip) {
        String address = FAIL_ADDRESS;

        try {
            IpInfo ipInfo = Ip2RegionUtil.find(ip);
            if (ipInfo != null && !"0".equalsIgnoreCase(ipInfo.getProvince()) && !"0".equalsIgnoreCase(ipInfo.getCity())) {
                address = ipInfo.getProvince() + " " + ipInfo.getCity();
            }
        } catch (Exception e) {
            log.error("根据 IP 获取所在位置失败: ip={}", ip, e);
        }
        return address;
    }
}
