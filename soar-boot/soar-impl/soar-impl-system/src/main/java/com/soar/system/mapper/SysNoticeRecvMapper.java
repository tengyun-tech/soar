package com.soar.system.mapper;

import com.soar.system.domain.SysNoticeRecv;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统通知接收人 数据层
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
@Mapper
public interface SysNoticeRecvMapper {

	/**
     * 查询系统通知接收人信息
     * 
     * @param id 系统通知接收人ID
     * @return 系统通知接收人信息
     */
	SysNoticeRecv selectById(Long id);
	
	/**
     * 查询系统通知接收人列表
     *
	 * @param notice 通知ID
	 * @param userId 用户编号
     * @return 系统通知接收人集合
     */
	List<SysNoticeRecv> selectList( @Param("notice") Long notice, @Param("userId") Long userId);
	
	/**
     * 新增系统通知接收人
     * 
     * @param sysNoticeRecv 系统通知接收人信息
     * @return 结果
     */
	int insert(SysNoticeRecv sysNoticeRecv);
	
	/**
     * 修改系统通知接收人
     * 
     * @param sysNoticeRecv 系统通知接收人信息
     * @return 结果
     */
	int updateById(SysNoticeRecv sysNoticeRecv);
	
	/**
     * 删除系统通知接收人
     * 
     * @param id 系统通知接收人ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统通知接收人
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int batchDelete(Long[] ids);

	/**
	 * 根据通知公告ID删除接收人

	 * @param notice 通知公告ID
	 * @return 删除条数
	 * @author apple
	 * @date 2023/5/28 23:28
	 */
    int deleteByNotice(Long notice);
}