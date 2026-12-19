package com.soar.cache.model;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.boot.autoconfigure.cache.CacheType;

/**
 * 缓存信息
 *
 * @author apple
 * @date 2022/03/23 18:18
 */
@Schema(description = "缓存信息")
public class CacheInfo {
    /**
     * 内存总量
     */
    @Schema(description = "内存总量")
    private Long total;

    /**
     * 已用内存
     */
    @Schema(description = "已用内存")
    private Long used;

    /**
     * 模式，集群，单机
     */
    @Schema(description = "模式，集群，单机")
    private String mode;

    /**
     * 缓存类型
     */
    @Schema(description = "缓存类型")
    private CacheType type;
    /**
     * 缓存版本
     */
    @Schema(description = "缓存版本")
    private String version;
    /**
     * os
     */
    @Schema(description = "os")
    private String os;
    /**
     * 缓存ip
     */
    @Schema(description = "缓存ip")
    private String ip;
    /**
     * 端口
     */
    @Schema(description = "端口")
    private Integer port;
    /**
     * 自服务器启动以来，经过的秒数
     */
    @Schema(description = "自服务器启动以来，经过的秒数")
    private Long uptimeInSeconds;
    /**
     * 已连接客户端的数量
     */
    @Schema(description = "已连接客户端的数量")
    private Integer connectedClients;
    /**
     * Key数量
     */
    @Schema(description = "Key数量")
    private Long dbSize;
    /**
     * cpu使用率
     */
    @Schema(description = "cpu使用率")
    private double usedCpu;

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public Long getUsed() {
        return used;
    }

    public void setUsed(Long used) {
        this.used = used;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public CacheType getType() {
        return type;
    }

    public void setType(CacheType type) {
        this.type = type;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public Long getUptimeInSeconds() {
        return uptimeInSeconds;
    }

    public void setUptimeInSeconds(Long uptimeInSeconds) {
        this.uptimeInSeconds = uptimeInSeconds;
    }

    public Integer getConnectedClients() {
        return connectedClients;
    }

    public void setConnectedClients(Integer connectedClients) {
        this.connectedClients = connectedClients;
    }

    public Long getDbSize() {
        return dbSize;
    }

    public void setDbSize(Long dbSize) {
        this.dbSize = dbSize;
    }

    public double getUsedCpu() {
        return usedCpu;
    }

    public void setUsedCpu(double usedCpu) {
        this.usedCpu = usedCpu;
    }
}
