package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import com.soar.system.mapper.SysDictItemMapper;
import org.springframework.stereotype.Service;
import com.soar.util.StringUtils;
import com.soar.system.mapper.SysDictMapper;
import com.soar.system.domain.SysDict;
import com.soar.system.service.ISysDictService;

import java.util.Date;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

/**
 * 字典分类 服务层实现
 *
 * @author admin
 * @date 2026/03/28 09:52
 */
@Service
@Slf4j
public class SysDictServiceImpl implements ISysDictService {

    private final SysDictMapper sysDictMapper;
    private final SysDictItemMapper sysDictItemMapper;

    public SysDictServiceImpl(SysDictMapper sysDictMapper, SysDictItemMapper sysDictItemMapper) {
        this.sysDictMapper = sysDictMapper;
        this.sysDictItemMapper = sysDictItemMapper;
    }

    /**
     * 查询字典分类信息
     *
     * @param id 字典分类ID
     * @return 字典分类信息
     */
    @Override
    public SysDict selectById(Long id) {
        return sysDictMapper.selectById(id);
    }

    /**
     * 查询字典分类列表
     *
     * @param dictCode 字典编码
     * @param dictName 字典名称
     * @param status   状态
     * @return 字典分类集合
     */
    @Override
    public List<SysDict> selectList(String dictCode, String dictName, Integer status) {
        return sysDictMapper.selectList(dictCode, dictName, status);
    }

    /**
     * 新增字典分类
     *
     * @param sysDict 字典分类信息
     * @return 结果
     */
    @Override
    public boolean insert(SysDict sysDict) {
        if (sysDict.getCreatedAt() == null) sysDict.setCreatedAt(new Date());
        try {
            if (sysDict.getCreatedBy() != null) sysDict.setCreatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        sysDict.setUpdatedAt(sysDict.getCreatedAt());
        sysDict.setUpdatedBy(sysDict.getCreatedBy());
        return sysDictMapper.insert(sysDict) > 0;
    }

    /**
     * 修改字典分类
     *
     * @param sysDict 字典分类信息
     * @return 结果
     */
    @Override
    public boolean update(SysDict sysDict) {
        sysDict.setUpdatedAt(new Date());
        try {
            if (sysDict.getUpdatedBy() != null) {
                sysDict.setUpdatedBy(SecurityUtil.getUserId());
            }
        } catch (Exception e) {
            log.error("未登录");
        }
        return sysDictMapper.updateById(sysDict) > 0;
    }

    /**
     * 保存字典分类
     *
     * @param sysDict 字典分类信息
     * @return 结果
     */
    @Override
    public boolean save(SysDict sysDict) {
        if (StringUtils.isNotNull(sysDict.getId())) {
            return update(sysDict);
        }
        return insert(sysDict);
    }

    /**
     * 删除字典分类信息
     *
     * @param id 字典分类ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        return sysDictMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除字典分类对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        return sysDictMapper.deleteByIds(ids) > 0;
    }

    @Override
    public SysDict selectByCode(String dictCode) {
        SysDict dict = sysDictMapper.selectByCode(dictCode);
        dict.setItems(sysDictItemMapper.selectByDictId(dict.getId()));
        return dict;
    }

}
