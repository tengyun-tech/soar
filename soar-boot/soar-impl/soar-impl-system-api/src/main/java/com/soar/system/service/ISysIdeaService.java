package com.soar.system.service;

import com.soar.system.domain.SysIdea;
import com.soar.system.domain.SysIdeaReply;

import java.util.List;

/**
 * 系统意见建议 Service接口
 * 
 * @author apple
 * @date 2023/07/23 15:27
 */
public interface ISysIdeaService {
	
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
	 * @param type 类型,1-功能建议,2-BUG反馈,3-业务咨询
	 * @param content 内容
	 * @param contact 联系方式
	 * @param status 状态,0-未回复,1-已回复
	 * @param createdBy 创建人
     * @return 系统意见建议集合
     */
	List<SysIdea> selectList(String type,String content,String contact,Integer status, Long createdBy);
	
	/**
     * 新增系统意见建议
     * 
     * @param sysIdea 系统意见建议信息
     * @return 结果
     */
	boolean insert(SysIdea sysIdea);
	
	/**
     * 修改系统意见建议
     * 
     * @param sysIdea 系统意见建议信息
     * @return 结果
     */
	boolean update(SysIdea sysIdea);
	
	/**
     * 保存系统意见建议
     * 
     * @param sysIdea 系统意见建议信息
     * @return 结果
     */
	boolean save(SysIdea sysIdea);
	
	/**
     * 删除系统意见建议信息
     * 
     * @param id 系统意见建议ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统意见建议信息
     * 
     * @param uids 需要删除的系统意见建议ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

	/**
	* 回复

	* @param idea 建议ID
	* @param content 内容
	* @param replyFrom 回复人
	* @param replyTo 回复对象
	* @return com.soar.system.domain.SysIdeaReply
	* @author apple
	* @date 2023/7/23 17:35
	*/
	SysIdeaReply reply(String ideaId, String content, Long replyFrom, Long replyTo);
}
