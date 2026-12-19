package com.soar.system.service.impl;

import com.soar.system.domain.SysSmsRecords;
import com.soar.system.mapper.SysSmsRecordsMapper;
import com.soar.system.service.ISysSmsRecordsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 系统短信记录 服务层实现
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@Service
@Slf4j
public class SysSmsRecordsServiceImpl implements ISysSmsRecordsService {

	private final SysSmsRecordsMapper sysSmsRecordsMapper;

	public SysSmsRecordsServiceImpl(SysSmsRecordsMapper sysSmsRecordsMapper) {
		this.sysSmsRecordsMapper = sysSmsRecordsMapper;
	}

	/**
     * 查询系统短信记录信息
     *
	 * @param id 系统短信记录ID
	 * @return 系统短信记录信息
     */
	@Override
	public SysSmsRecords selectById(Long id){
	    return sysSmsRecordsMapper.selectById(id);
	}
	
	/**
	 * 查询系统短信记录列表
	 *
	 * @param templateId 模板记录ID
	 * @param recipientPhone 接收手机号
	 * @param status 状态
	 * @return 系统短信记录集合
     */
	@Override
	public List<SysSmsRecords> selectList(String templateId,String recipientPhone,String status){
		return sysSmsRecordsMapper.selectList(templateId,recipientPhone,status);
	}
	
    /**
     * 新增系统短信记录
     * 
     * @param sysSmsRecords 系统短信记录信息
     * @return 结果
     */
	@Override
	public boolean insert(SysSmsRecords sysSmsRecords){
		sysSmsRecords.setCreatedAt(new Date());
	    return sysSmsRecordsMapper.insert(sysSmsRecords) > 0;
	}
	
	/**
     * 修改系统短信记录
     * 
     * @param sysSmsRecords 系统短信记录信息
     * @return 结果
     */
	@Override
	public boolean update(SysSmsRecords sysSmsRecords){
		sysSmsRecords.setUpdatedAt(new Date());
	    return sysSmsRecordsMapper.updateById(sysSmsRecords) > 0;
	}
	
	/**
     * 删除系统短信记录信息
     * 
     * @param id 系统短信记录ID
     * @return 结果
     */
	@Override
	public boolean deleteById(Long id){
	    return sysSmsRecordsMapper.deleteById(id) > 0;
	}
	
	/**
     * 批量删除系统短信记录对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Long[] ids){
		return sysSmsRecordsMapper.deleteByIds(ids) > 0;
	}
	
}
