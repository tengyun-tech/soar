package com.soar.system.service.impl;

import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysDiskFolder;
import com.soar.system.mapper.SysDiskFolderMapper;
import com.soar.system.service.ISysDiskFolderService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统文件目录 服务层实现
 * 
 * @author apple
 * @date 2023/05/27 10:31
 */
@Service
public class SysDiskFolderServiceImpl implements ISysDiskFolderService{

	private final SysDiskFolderMapper sysDiskFolderMapper;

	public SysDiskFolderServiceImpl(SysDiskFolderMapper sysDiskFolderMapper) {
		this.sysDiskFolderMapper = sysDiskFolderMapper;
	}

	/**
     * 查询系统文件目录信息
     *
	 * @param id 系统文件目录ID
	 * @return 系统文件目录信息
     */
	@Override
	public SysDiskFolder selectById(Long id){
	    return sysDiskFolderMapper.selectById(id);
	}
	
	/**
	 * 查询系统文件目录列表
	 *
	 * @param pid 上级目录
	 * @param name 目录名称
	 * @return 系统文件目录集合
     */
	@Override
	public List<SysDiskFolder> selectList(Long pid,String name){
		return sysDiskFolderMapper.selectList(pid,name);
	}
	
    /**
     * 新增系统文件目录
     * 
     * @param sysDiskFolder 系统文件目录信息
     * @return 结果
     */
	@Override
	public boolean insert(SysDiskFolder sysDiskFolder){
		if (sysDiskFolder.getId() == null) {
			sysDiskFolder.setId(IdUtils.nextId());
		}
	    return sysDiskFolderMapper.insert(sysDiskFolder) > 0;
	}
	
	/**
     * 修改系统文件目录
     * 
     * @param sysDiskFolder 系统文件目录信息
     * @return 结果
     */
	@Override
	public boolean update(SysDiskFolder sysDiskFolder){
	    return sysDiskFolderMapper.updateById(sysDiskFolder) > 0;
	}
	
	/**
     * 保存系统文件目录
     * 
     * @param sysDiskFolder 系统文件目录信息
     * @return 结果
     */
	@Override
	public boolean save(SysDiskFolder sysDiskFolder){
		int rows = 0;
		if (sysDiskFolder.getId() != null){
		    rows = sysDiskFolderMapper.updateById(sysDiskFolder);
		}
		else{
		    rows = sysDiskFolderMapper.insert(sysDiskFolder);
		}
		return rows > 0;
	}
	
	/**
     * 删除系统文件目录信息
     * 
     * @param id 系统文件目录ID
     * @return 结果
     */
	@Override
	public boolean deleteById(Long id){
	    return sysDiskFolderMapper.deleteById(id) > 0;
	}
	
	/**
     * 批量删除系统文件目录对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Long[] ids){
		return sysDiskFolderMapper.deleteByIds(ids) > 0;
	}
	
}
