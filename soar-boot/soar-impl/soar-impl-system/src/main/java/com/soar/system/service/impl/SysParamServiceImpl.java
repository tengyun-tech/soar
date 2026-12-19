package com.soar.system.service.impl;

import com.soar.system.enums.ParamKey;
import com.soar.util.Convert;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysParam;
import com.soar.system.mapper.SysParamMapper;
import com.soar.system.service.ISysParamService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 参数配置 服务层实现
 *
 * @author apple
 * @date 2022/03/23
 */
@Service
public class SysParamServiceImpl implements ISysParamService {

    private final SysParamMapper sysParamMapper;

    public SysParamServiceImpl(SysParamMapper sysParamMapper) {
        this.sysParamMapper = sysParamMapper;
    }

    /**
     * 查询参数配置信息
     *
     * @param id 参数配置ID
     * @return 参数配置信息
     */
    @Override
    @Cacheable(value = "SysParamServiceImpl", keyGenerator = "customKeyGenerator")
    public SysParam selectById(Long id) {
        return sysParamMapper.selectById(id);
    }

    /**
     * 查询参数配置列表
     *
     * @param param 参数配置信息
     * @return 参数配置集合
     */
    @Override
    public List<SysParam> selectList(SysParam param) {
        return sysParamMapper.selectList(param);
    }

    /**
     * 新增参数配置
     *
     * @param param 参数配置信息
     * @return 结果
     */
    @Override
    @CacheEvict(value = "SysParamController", allEntries = true)
    public boolean insert(SysParam param) {
        ensureId(param);
        return sysParamMapper.insert(param) > 0;
    }

    /**
     * 修改参数配置
     *
     * @param param 参数配置信息
     * @return 结果
     */
    @Override
    @CacheEvict(value = "SysParamController", allEntries = true)
    public boolean update(SysParam param) {
        return sysParamMapper.update(param) > 0;
    }

    /**
     * 保存参数配置
     *
     * @param param 参数配置信息
     * @return 结果
     */
    @Override
    public boolean save(SysParam param) {
        Long id = param.getId();
        if (StringUtils.isNotNull(id)) {
            return this.update(param);
        } else {
            return this.insert(param);
        }
    }

    /**
     * 删除参数配置信息
     *
     * @param id 参数配置ID
     * @return 结果
     */
    @Override
    @CacheEvict(value = "SysParamController", allEntries = true)
    public boolean deleteById(Long id) {
        return sysParamMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除参数配置对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    @CacheEvict(value = "SysParamController", allEntries = true)
    public boolean deleteByIds(Long[] ids) {
        return sysParamMapper.deleteByIds(ids) > 0;
    }

    /**
     * 校验参数键名是否唯一
     *
     * @param param 参数配置信息
     * @return 结果
     */
    @Override
    public boolean checkKeyUnique(SysParam param) {
        Long configId = StringUtils.isNull(param.getId()) ? Long.valueOf(-1L) : param.getId();
        SysParam info = sysParamMapper.checkKeyUnique(param.getCode());
        if (StringUtils.isNotNull(info) && info.getId().longValue() != configId.longValue()) {
            return false;
        }
        return true;
    }

    /**
     * 根据键名查询参数配置信息
     *
     * @param code 参数key
     * @return 参数键值
     */
    @Override
    public String selectByCode(String code) {
        SysParam param = new SysParam();
        param.setCode(code);
        List<SysParam> sysParamList = sysParamMapper.selectList(param);
        if (sysParamList != null && !sysParamList.isEmpty()) {
            return sysParamList.get(0).getValue();
        }
        return StringUtils.EMPTY;
    }

    public String getParam(ParamKey key) {
        SysParam param = new SysParam();
        param.setCode(key.getCode());
        List<SysParam> sysParamList = sysParamMapper.selectList(param);
        if (sysParamList != null && !sysParamList.isEmpty()) {
            return sysParamList.get(0).getValue();
        }
        //不存在，自动创建
        param = createDefaultConfig(key);
        return param.getValue();
    }
    private SysParam createDefaultConfig(ParamKey key) {
        SysParam param = new SysParam();
        param.setCode(key.getCode());
        param.setName(key.getName());
        param.setValue(key.getValue());
        param.setRemark(key.getName());
        param.setIsBuiltin(true);
        param.setCreatedBy(1L);
        param.setCreatedAt(new Date());
        param.setUpdatedBy(1L);
        param.setUpdatedAt(new Date());
        ensureId(param);
        sysParamMapper.insert(param);
        return param;
    }

    private void ensureId(SysParam param) {
        if (param.getId() == null) {
            param.setId(IdUtils.nextId());
        }
    }

    private SysParam updateDefaultConfig(ParamKey key) {
        SysParam param = new SysParam();
        param.setCode(key.getCode());
        param.setName(key.getName());
        param.setIsBuiltin(true);

        List<SysParam> sysParamList = sysParamMapper.selectList(param);
        if(sysParamList !=null && !sysParamList.isEmpty()) {
            param = sysParamList.get(0);
            param.setValue(key.getValue());
            sysParamMapper.update(param);
        }
        return param;
    }

    @Override
    public Integer getParamInt(ParamKey code) {
        String val = getParam(code);
        Integer i = Convert.toInt(val);
        if (i == null) {
            SysParam config = updateDefaultConfig(code);
            i = Convert.toInt(config.getValue());
        }
        return i;
    }
}
