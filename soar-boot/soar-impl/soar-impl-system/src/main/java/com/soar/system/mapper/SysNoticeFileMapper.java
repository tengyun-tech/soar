package com.soar.system.mapper;

import com.soar.system.domain.SysNoticeFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统消息文件 数据层
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
@Mapper
public interface SysNoticeFileMapper {

	/**
     * 查询系统消息文件信息
     * 
     * @param id 系统消息文件ID
     * @return 系统消息文件信息
     */
	SysNoticeFile selectById(Long id);
	
	/**
     * 查询系统消息文件列表
     *
	 * @param notice 通知id
	 * @param file 文件id
     * @return 系统消息文件集合
     */
	List<SysNoticeFile> selectList( @Param("notice") Long notice, @Param("fid") Long file);
	
	/**
     * 新增系统消息文件
     * 
     * @param sysNoticeFile 系统消息文件信息
     * @return 结果
     */
	int insert(SysNoticeFile sysNoticeFile);
	
	/**
     * 修改系统消息文件
     * 
     * @param sysNoticeFile 系统消息文件信息
     * @return 结果
     */
	int updateById(SysNoticeFile sysNoticeFile);
	
	/**
     * 删除系统消息文件
     * 
     * @param id 系统消息文件ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统消息文件
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

	/**
	 * 删除通知文件
	 *
	* @param notice
	 * @return int
	 * @author yangzn
	 * @date 2023/11/6 11:38
	 */
	int deleteByNotice(Long notice);
	
}