package com.soar.system.service;

import com.soar.system.domain.SysParam;
import com.soar.system.enums.ParamKey;

import java.util.List;

/**
 * 参数配置 服务层
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ISysParamService {

    /**
     * 查询参数配置信息
     *
     * @param id 参数配置ID
     * @return 参数配置信息
     */
    SysParam selectById(Long id);

    /**
     * 查询参数配置列表
     *
     * @param param 参数配置信息
     * @return 参数配置集合
     */
    List<SysParam> selectList(SysParam param);

    /**
     * 新增参数配置
     *
     * @param param 参数配置信息
     * @return 结果
     */
    boolean insert(SysParam param);

    /**
     * 修改参数配置
     *
     * @param param 参数配置信息
     * @return 结果
     */
    boolean update(SysParam param);

    /**
     * 保存参数配置
     *
     * @param param 参数配置信息
     * @return 结果
     */
    boolean save(SysParam param);

    /**
     * 删除参数配置信息
     *
     * @param id 参数配置ID
     * @return 结果
     */
    boolean deleteById(Long id);

    /**
     * 批量删除参数配置信息
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    boolean deleteByIds(Long[] ids);

    /**
     * 校验参数key是否唯一
     *
     * @param param 参数信息
     * @return 结果
     */
    boolean checkKeyUnique(SysParam param);


    /**
     * 根据键名查询参数配置信息
     *
     * @param code 参数键名
     * @return 参数键值
     */
    String selectByCode(String code);

    /**
     * 获取配置，如果不存在则自动创建
     *
     * @param key
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2024/2/19 16:15
     */
    String getParam(ParamKey key);

    /**
     * 获取配置，如果不存在则自动创建
     *
     * @param key
     * @return java.lang.Integer
     * @author Tengyun Tech
     * @date 2024/2/26 09:32
     */
    Integer getParamInt(ParamKey key);
}
