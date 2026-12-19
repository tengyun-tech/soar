package com.soar.util;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ip 信息
 *
 * @author apple
 * @date 2022/03/23
 */
@Schema(description = "ip 信息")
public class IpInfo {
    /**
     * 国家
     */
    @Schema(description = "国家")
    private String country;
    /**
     * 区域
     */
    @Schema(description = "区域")
    private String area;
    /**
     * 省
     */
    @Schema(description = "省")
    private String province;
    /**
     * 市
     */
    @Schema(description = "市")
    private String city;
    /**
     * 运营商
     */
    @Schema(description = "运营商")
    private String isp;

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getIsp() {
        return isp;
    }

    public void setIsp(String isp) {
        this.isp = isp;
    }
}
