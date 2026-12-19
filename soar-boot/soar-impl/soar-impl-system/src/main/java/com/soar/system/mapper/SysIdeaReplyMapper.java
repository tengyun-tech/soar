package com.soar.system.mapper;

import com.soar.system.domain.SysIdeaReply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统意见建议回复 数据层
 * 
 * @author apple
 * @date 2023/07/23 16:55
 */
@Mapper
public interface SysIdeaReplyMapper {

	/**
     * 查询系统意见建议回复信息
     * 
     * @param id 系统意见建议回复ID
     * @return 系统意见建议回复信息
     */
	SysIdeaReply selectById(Long id);
	
	/**
     * 查询系统意见建议回复列表
     *
	 * @param idea 意见ID
	 * @param content 回复内容
	 * @param replyTo 回复对象
	 * @param praise 点赞数量
     * @return 系统意见建议回复集合
     */
	List<SysIdeaReply> selectList( @Param("idea") Long idea, @Param("content") String content, @Param("replyTo") String replyTo, @Param("praise") Long praise);
	
	/**
     * 新增系统意见建议回复
     * 
     * @param sysIdeaReply 系统意见建议回复信息
     * @return 结果
     */
	int insert(SysIdeaReply sysIdeaReply);
	
	/**
     * 修改系统意见建议回复
     * 
     * @param sysIdeaReply 系统意见建议回复信息
     * @return 结果
     */
	int updateById(SysIdeaReply sysIdeaReply);
	
	/**
     * 删除系统意见建议回复
     * 
     * @param id 系统意见建议回复ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统意见建议回复
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);
	
}