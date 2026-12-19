package com.soar.system.service;

import com.soar.system.domain.SysIdeaReply;

import java.util.List;

/**
 * 系统意见建议回复 Service接口
 * 
 * @author apple
 * @date 2023/07/23 16:55
 */
public interface ISysIdeaReplyService {
	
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
	List<SysIdeaReply> selectList(Long idea,String content,String replyTo,Long praise);
	
	/**
     * 新增系统意见建议回复
     * 
     * @param sysIdeaReply 系统意见建议回复信息
     * @return 结果
     */
	boolean insert(SysIdeaReply sysIdeaReply);
	
	/**
     * 修改系统意见建议回复
     * 
     * @param sysIdeaReply 系统意见建议回复信息
     * @return 结果
     */
	boolean update(SysIdeaReply sysIdeaReply);
	
	/**
     * 保存系统意见建议回复
     * 
     * @param sysIdeaReply 系统意见建议回复信息
     * @return 结果
     */
	boolean save(SysIdeaReply sysIdeaReply);
	
	/**
     * 删除系统意见建议回复信息
     * 
     * @param id 系统意见建议回复ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统意见建议回复信息
     * 
     * @param ids 需要删除的系统意见建议回复ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

	/**
	* 根据建议查询回复记录

	* @param idea
	* @return java.util.List<com.soar.system.domain.SysIdeaReply>
	* @author apple
	* @date 2023/7/23 17:03
	*/
    List<SysIdeaReply> selectByIdea(Long idea);
}
