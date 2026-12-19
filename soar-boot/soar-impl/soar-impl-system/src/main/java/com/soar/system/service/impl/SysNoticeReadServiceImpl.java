package com.soar.system.service.impl;

import com.soar.util.StringUtils;
import com.soar.system.domain.SysNoticeRead;
import com.soar.system.mapper.SysNoticeReadMapper;
import com.soar.system.service.ISysNoticeReadService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 通知公告已读 服务层实现
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
@Service
public class SysNoticeReadServiceImpl implements ISysNoticeReadService{

	private final SysNoticeReadMapper sysNoticeReadMapper;

	public SysNoticeReadServiceImpl(SysNoticeReadMapper sysNoticeReadMapper) {
		this.sysNoticeReadMapper = sysNoticeReadMapper;
	}

	/**
     * 查询通知公告已读信息
     *
	 * @param id 通知公告已读ID
	 * @return 通知公告已读信息
     */
	@Override
	public SysNoticeRead selectById(Long id){
	    return sysNoticeReadMapper.selectById(id);
	}
	
	/**
	 * 查询通知公告已读列表
	 *
	 * @param userId 关联用户编号
	 * @param notice 关联通知公告ID
	 * @return 通知公告已读集合
     */
	@Override
	public List<SysNoticeRead> selectList(Long userId,Long notice){
		return sysNoticeReadMapper.selectList(userId,notice);
	}
	
    /**
     * 新增通知公告已读
     * 
     * @param sysNoticeRead 通知公告已读信息
     * @return 结果
     */
	@Override
	public boolean insert(SysNoticeRead sysNoticeRead){
	    return sysNoticeReadMapper.insert(sysNoticeRead) > 0;
	}
	
	/**
     * 修改通知公告已读
     * 
     * @param sysNoticeRead 通知公告已读信息
     * @return 结果
     */
	@Override
	public boolean update(SysNoticeRead sysNoticeRead){
	    return sysNoticeReadMapper.updateById(sysNoticeRead) > 0;
	}
	
	/**
     * 保存通知公告已读
     * 
     * @param sysNoticeRead 通知公告已读信息
     * @return 结果
     */
	@Override
	public boolean save(SysNoticeRead sysNoticeRead){
	    Long id = sysNoticeRead.getId();
		int rows = 0;
		if (StringUtils.isNotNull(id)){
		    rows = sysNoticeReadMapper.updateById(sysNoticeRead);
		}
		else{
		    rows = sysNoticeReadMapper.insert(sysNoticeRead);
		}
		return rows > 0;
	}
	
	/**
     * 删除通知公告已读信息
     * 
     * @param id 通知公告已读ID
     * @return 结果
     */
	@Override
	public boolean deleteById(Long id){
	    return sysNoticeReadMapper.deleteById(id) > 0;
	}
	
	/**
     * 批量删除通知公告已读对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Long[] ids){
		return sysNoticeReadMapper.deleteByIds(ids) > 0;
	}
	
}
