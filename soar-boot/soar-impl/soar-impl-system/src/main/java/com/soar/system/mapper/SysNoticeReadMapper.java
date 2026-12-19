package com.soar.system.mapper;

import com.soar.system.domain.SysNoticeRead;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 通知公告已读 数据层
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
@Mapper
public interface SysNoticeReadMapper {

	/**
     * 查询通知公告已读信息
     * 
     * @param id 通知公告已读ID
     * @return 通知公告已读信息
     */
	SysNoticeRead selectById(Long id);
	
	/**
     * 查询通知公告已读列表
     *
	 * @param userId 关联用户编号
	 * @param notice 关联通知公告ID
     * @return 通知公告已读集合
     */
	List<SysNoticeRead> selectList( @Param("userId") Long userId, @Param("notice") Long notice);
	
	/**
     * 新增通知公告已读
     * 
     * @param sysNoticeRead 通知公告已读信息
     * @return 结果
     */
	int insert(SysNoticeRead sysNoticeRead);
	
	/**
     * 修改通知公告已读
     * 
     * @param sysNoticeRead 通知公告已读信息
     * @return 结果
     */
	int updateById(SysNoticeRead sysNoticeRead);
	
	/**
     * 删除通知公告已读
     * 
     * @param id 通知公告已读ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除通知公告已读
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

}