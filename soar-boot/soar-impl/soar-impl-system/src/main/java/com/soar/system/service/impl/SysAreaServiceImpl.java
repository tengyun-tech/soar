package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;
import com.soar.util.StringUtils;
import com.soar.system.mapper.SysAreaMapper;
import com.soar.system.domain.SysArea;
import com.soar.system.service.ISysAreaService;

import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * 地区 服务层实现
 * 
 * @author admin
 * @date 2025/01/12 20:27
 */
@Service
@Slf4j
public class SysAreaServiceImpl implements ISysAreaService{

	private final SysAreaMapper sysAreaMapper;

	public SysAreaServiceImpl(SysAreaMapper sysAreaMapper) {
		this.sysAreaMapper = sysAreaMapper;
	}

	/**
     * 查询地区信息
     *
	 * @param id 地区ID
	 * @return 地区信息
     */
	@Override
	public SysArea selectById(Integer id){
	    return sysAreaMapper.selectById(id);
	}
	
	/**
	 * 查询地区列表
	 *
	 * @param code 地区编码
	 * @param name 地区名称
	 * @param level 地区等级 分省市区
	 * @param ancestors 祖籍ID列表
	 * @param ancestorsName 祖籍名列表
	 * @param parentId 父id
	 * @return 地区集合
     */
	@Override
	public List<SysArea> selectList(Integer code,String name,Integer level,String ancestors,String ancestorsName,Integer parentId){
		return sysAreaMapper.selectList(code,name,level,ancestors,ancestorsName,parentId);
	}
	/**
	 * 根据完整区划名称链路查询区划代码
	 *
	 * @param ancestorsName 祖级名称链路
	 * @return 区划代码
	 */
	@Override
	public String selectCodeByAncestorsName(String ancestorsName){
		return sysAreaMapper.selectCodeByAncestorsName(ancestorsName);
	}
    /**
     * 新增地区
     * 
     * @param sysArea 地区信息
     * @return 结果
     */
	@Override
	public boolean insert(SysArea sysArea){
		if (sysArea.getCreatedAt() == null) sysArea.setCreatedAt(new Date());
		try {
			if (sysArea.getCreatedBy() == null) sysArea.setCreatedBy(SecurityUtil.getUserId());
		}catch (Exception e){
			log.error("未登录");
		}
		sysArea.setUpdatedAt(sysArea.getCreatedAt());
		sysArea.setUpdatedBy(sysArea.getCreatedBy());
	    return sysAreaMapper.insert(sysArea) > 0;
	}
	
	/**
     * 修改地区
     * 
     * @param sysArea 地区信息
     * @return 结果
     */
	@Override
	public boolean update(SysArea sysArea){
		sysArea.setUpdatedAt(new Date());
		try{
			sysArea.setUpdatedBy(SecurityUtil.getUserId());
		}catch (Exception e){
			log.error("未登录");
		}
	    return sysAreaMapper.updateById(sysArea) > 0;
	}
	
	/**
     * 保存地区
     * 
     * @param sysArea 地区信息
     * @return 结果
     */
	@Override
	public boolean save(SysArea sysArea){
	    Integer id = sysArea.getId();
		if (StringUtils.isNotNull(id)){
		    return update(sysArea);
		}
		return insert(sysArea);
	}
	
	/**
     * 删除地区信息
     * 
     * @param id 地区ID
     * @return 结果
     */
	@Override
	public boolean deleteById(Integer id){
	    return sysAreaMapper.deleteById(id) > 0;
	}
	
	/**
     * 批量删除地区对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Integer[] ids){
		return sysAreaMapper.deleteByIds(ids) > 0;
	}
	
}
