package com.soar.cache.service.impl;

import com.soar.cache.model.CacheItem;
import com.soar.cache.redis.ICacheService;
import com.soar.cache.refresh.CacheSupportImpl;
import com.soar.cache.refresh.RefreshRedisCache;
import com.soar.cache.service.ICacheDataService;
import com.soar.util.DateUtils;
import com.soar.util.StringUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class CacheDataServiceImpl implements ICacheDataService {
    private final CacheManager cacheManager;
    private final ICacheService cacheService;

    public CacheDataServiceImpl(CacheManager cacheManager, ICacheService cacheService) {
        this.cacheManager = cacheManager;
        this.cacheService = cacheService;
    }

    @Override
    public Map<String, Object> selectList(String name, String type, Integer pageNo, Integer pageSize) {
        if (pageNo == null) pageNo = 1;
        if (pageSize == null) pageSize = 10;
        List<CacheItem> out = new ArrayList<>();
        String pattern = "*";
        if (!StringUtils.isEmpty(name)) {
            pattern = name + pattern;
        }
        if (!StringUtils.isEmpty(type)) {
            if (CacheItem.TYPE_1.equals(type)) {
                pattern = pattern + "ServiceImpl:*";
            } else if (CacheItem.TYPE_3.equals(type)) {
                pattern = CacheSupportImpl.INVOCATION_CACHE_KEY_SUFFIX + pattern;
            } else if (CacheItem.TYPE_4.equals(type)) {
                pattern = "account:" + pattern;
            } else if (CacheItem.TYPE_5.equals(type)) {
                pattern = "token:" + pattern;
            }
        }

        Set<String> keys = cacheService.keys(pattern);
        String[] keyArr = keys.toArray(new String[]{});
        long id = 1;
        int start = (pageNo - 1) * pageSize;
        int end = Math.min(start + pageSize, keyArr.length);
        for (int i = start; i < end; i++) {
            String key = keyArr[i];
            if (!StringUtils.isEmpty(name) && !key.startsWith(name)) {
                continue;
            }
            CacheItem item = parseCache(key);
            item.setId(id++);
            item.setExpire(DateUtils.diff2str(cacheService.getExpire(key, TimeUnit.MILLISECONDS)));
            out.add(item);
        }
        out.sort(new Comparator<CacheItem>() {
            @Override
            public int compare(CacheItem o1, CacheItem o2) {
                if (o1.getName() == null) {
                    return -1;
                }
                if (o2.getName() == null) {
                    return 1;
                }
                return o1.getName().compareTo(o2.getName());
            }
        });
        Map<String, Object> dataTable = new HashMap<>();
        dataTable.put("rows", out);
        dataTable.put("total", keyArr.length);
        return dataTable;
    }

    @Override
    public boolean remove(String key) throws Exception {
        return cacheService.remove(key);
    }

    @Override
    public boolean refresh(String key) {
        //只有业务数据可刷新
        String name = getCacheName(key);
        key = key.substring(name.length() + 1);
        Cache cache = cacheManager.getCache(name);
        if (cache instanceof RefreshRedisCache) {
            RefreshRedisCache refreshRedisCache = (RefreshRedisCache) cache;
            refreshRedisCache.refreshCache(key, true);
            return true;
        }
        return false;
    }

    @Override
    public CacheItem info(String key) {
        CacheItem item = parseCache(key);
        item.setExpire(DateUtils.diff2str(cacheService.getExpire(key, TimeUnit.MILLISECONDS)));
        item.setValue(cacheService.get(key));
        return item;
    }

    private CacheItem parseCache(String key) {
        CacheItem item = new CacheItem();
        item.setId(0);
        item.setKey(key);
        String item_type = CacheItem.TYPE_2;
        String _name = key;
        if (key.indexOf(":") > 0) {
            _name = _name.substring(0, key.indexOf(":"));
            if (_name.endsWith("ServiceImpl")) {
                item_type = CacheItem.TYPE_1;
            } else if (key.startsWith(CacheSupportImpl.INVOCATION_CACHE_KEY_SUFFIX)) {
                item_type = CacheItem.TYPE_3;
            } else if (key.startsWith("account")) {
                item_type = CacheItem.TYPE_4;
            } else if (key.startsWith("token")) {
                item_type = CacheItem.TYPE_5;
            }
            item.setType(item_type);
            item.setName(_name);
        }
        return item;
    }

    private String getCacheName(String key) {
        String[] arr = key.split(":");
        return arr[0];
    }
}
