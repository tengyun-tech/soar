package com.soar.cache.service;

import com.soar.cache.model.CacheItem;

import java.util.Map;

public interface ICacheDataService {
    /**
     * 获取所有缓存信息
     *
     * @param name     名称
     * @param type     0-全部数据,1-业务数据,2-非业务数据
     * @param pageNo   页码，从1开始
     * @param pageSize 每页查询数量
     * @return java.util.List<com.soar.cache.model.CacheItem>
     * @author Tengyun Tech
     * @date 2024/1/25 21:53
     */
    Map<String,Object> selectList(String name, String type, Integer pageNo, Integer pageSize);

    /**
     * 删除缓存
     *
     * @param key
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/1/25 21:53
     */
    boolean remove(String key) throws Exception;

    /**
     * 刷新
     *
     * @param key
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/1/25 21:56
     */
    boolean refresh(String key);

    /**
     * 获取缓存详情
     *
    * @param key
     * @return java.lang.Object
     * @author Tengyun Tech
     * @date 2024/1/29 17:13
     */
    CacheItem info(String key);
}
