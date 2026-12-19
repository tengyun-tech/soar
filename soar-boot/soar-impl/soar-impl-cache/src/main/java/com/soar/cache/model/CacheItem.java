package com.soar.cache.model;

import java.util.List;

public class CacheItem {
    /**
     * 全部
     */
    public static String TYPE_0 = "0";
    /**
     * 业务数据
     */
    public static String TYPE_1 = "1";
    /**
     * 其它数据
     */
    public static String TYPE_2 = "2";
    /**
     * 自动更新，name=invocation
     */
    public static String TYPE_3 = "3";
    /**
     * 账号信息
     */
    public static String TYPE_4 = "4";
    /**
     * 登录鉴权
     */
    public static String TYPE_5 = "5";
    private long id;
    private String type;
    private String name;
    private String key;
    private Object value;
    private String expire;
    private String size;
    private List<CacheItem> children;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public String getExpire() {
        return expire;
    }

    public void setExpire(String expire) {
        this.expire = expire;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public List<CacheItem> getChildren() {
        return children;
    }

    public void setChildren(List<CacheItem> children) {
        this.children = children;
    }
}
