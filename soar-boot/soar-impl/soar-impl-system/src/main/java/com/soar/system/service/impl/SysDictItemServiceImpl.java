package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import org.springframework.stereotype.Service;
import com.soar.util.StringUtils;
import com.soar.system.mapper.SysDictItemMapper;
import com.soar.system.domain.SysDictItem;
import com.soar.system.service.ISysDictItemService;

import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * 字典明细 服务层实现
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
@Service
@Slf4j
public class SysDictItemServiceImpl implements ISysDictItemService{

	private final SysDictItemMapper sysDictItemMapper;

	public SysDictItemServiceImpl(SysDictItemMapper sysDictItemMapper) {
		this.sysDictItemMapper = sysDictItemMapper;
	}

	/**
     * 查询字典明细信息
     *
	 * @param id 字典明细ID
	 * @return 字典明细信息
     */
	@Override
	public SysDictItem selectById(Long id){
	    return sysDictItemMapper.selectById(id);
	}
	
	/**
	 * 查询字典明细列表
	 *
	 * @param dictId 字典ID
	 * @param itemCode 编码
	 * @param itemName 名称
	 * @param parentId 上级ID
	 * @param status 状态
	 * @return 字典明细集合
     */
	@Override
	public List<SysDictItem> selectList(Long dictId,String itemCode,String itemName,String parentId,Integer status){
		return sysDictItemMapper.selectList(dictId,itemCode,itemName,parentId,status);
	}
	
    /**
     * 新增字典明细
     * 
     * @param sysDictItem 字典明细信息
     * @return 结果
     */
	@Override
	public boolean insert(SysDictItem sysDictItem){
		if (sysDictItem.getCreatedAt() == null) sysDictItem.setCreatedAt(new Date());
		try {
			if (sysDictItem.getCreatedBy()!=null) sysDictItem.setCreatedBy(SecurityUtil.getUserId());
		}catch (Exception e){
			log.error("未登录");
		}
		sysDictItem.setUpdatedAt(sysDictItem.getCreatedAt());
		sysDictItem.setUpdatedBy(sysDictItem.getCreatedBy());
	    return sysDictItemMapper.insert(sysDictItem) > 0;
	}
	
	/**
     * 修改字典明细
     * 
     * @param sysDictItem 字典明细信息
     * @return 结果
     */
	@Override
	public boolean update(SysDictItem sysDictItem){
		sysDictItem.setUpdatedAt(new Date());
		try{
			if(sysDictItem.getUpdatedBy() != null) {
				sysDictItem.setUpdatedBy(SecurityUtil.getUserId());
			}
		}catch (Exception e){
			log.error("未登录");
		}
	    return sysDictItemMapper.updateById(sysDictItem) > 0;
	}
	
	/**
     * 保存字典明细
     * 
     * @param sysDictItem 字典明细信息
     * @return 结果
     */
	@Override
	public boolean save(SysDictItem sysDictItem){
		if (StringUtils.isNotNull(sysDictItem.getId())){
		    return update(sysDictItem);
		}
		return insert(sysDictItem);
	}
	
	/**
     * 删除字典明细信息
     * 
     * @param id 字典明细ID
     * @return 结果
     */
	@Override
	public boolean deleteById(Long id){
	    return sysDictItemMapper.deleteById(id) > 0;
	}
	
	/**
     * 批量删除字典明细对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Long[] ids){
		return sysDictItemMapper.deleteByIds(ids) > 0;
	}
	
}
