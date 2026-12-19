package com.soar.system.mapper;


import com.soar.system.domain.SysParam;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 参数配置 数据层
 *
 * @author apple
 * @date 2022/03/23
 */
@Mapper
public interface SysParamMapper {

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
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    List<SysParam> selectList(SysParam config);

    /**
     * 新增参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    int insert(SysParam config);

    /**
     * 修改参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    int update(SysParam config);

    /**
     * 删除参数配置
     *
     * @param id 参数配置ID
     * @return 结果
     */
    int deleteById(Long id);

    /**
     * 批量删除参数配置
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

    /**
     * 查看key是否唯一
     *
     * @param code key
     * @return 结果
     */
    SysParam checkKeyUnique(String code);
}
