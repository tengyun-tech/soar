package com.soar.system.mapper;

import com.soar.system.domain.SysIdea;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统意见建议 数据层
 *
 * @author apple
 * @date 2023/07/23 15:27
 */
@Mapper
public interface SysIdeaMapper {

    /**
     * 查询系统意见建议信息
     *
     * @param id 系统意见建议ID
     * @return 系统意见建议信息
     */
    SysIdea selectById(Long id);

    /**
     * 查询系统意见建议列表
     *
     * @param type    类型,1-功能建议,2-BUG反馈,3-业务咨询
     * @param content 内容
     * @param contact 联系方式
     * @param status  状态,0-未回复,1-已回复
     * @param createdBy 创建人
     * @return 系统意见建议集合
     */
    List<SysIdea> selectList(@Param("type") String type, @Param("content") String content, @Param("contact") String contact, @Param("status") Integer status, @Param("createdBy") Long createdBy);

    /**
     * 新增系统意见建议
     *
     * @param sysIdea 系统意见建议信息
     * @return 结果
     */
    int insert(SysIdea sysIdea);

    /**
     * 修改系统意见建议
     *
     * @param sysIdea 系统意见建议信息
     * @return 结果
     */
    int updateById(SysIdea sysIdea);

    /**
     * 删除系统意见建议
     *
     * @param id 系统意见建议ID
     * @return 结果
     */
    int deleteById(Long id);

    /**
     * 批量删除系统意见建议
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

}
