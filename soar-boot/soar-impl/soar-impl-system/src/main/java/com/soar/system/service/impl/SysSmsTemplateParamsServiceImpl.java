package com.soar.system.service.impl;

import com.soar.system.domain.SysSmsTemplateParams;
import com.soar.system.mapper.SysSmsTemplateParamsMapper;
import com.soar.system.service.ISysSmsTemplateParamsService;
import com.soar.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 系统短信模板参数 服务层实现
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@Service
@Slf4j
public class SysSmsTemplateParamsServiceImpl implements ISysSmsTemplateParamsService {

	private final SysSmsTemplateParamsMapper sysSmsTemplateParamsMapper;

	public SysSmsTemplateParamsServiceImpl(SysSmsTemplateParamsMapper sysSmsTemplateParamsMapper) {
		this.sysSmsTemplateParamsMapper = sysSmsTemplateParamsMapper;
	}

	/**
     * 查询系统短信模板参数信息
     *
	 * @param id 系统短信模板参数ID
	 * @return 系统短信模板参数信息
     */
	@Override
	public SysSmsTemplateParams selectById(Long id){
	    return sysSmsTemplateParamsMapper.selectById(id);
	}
	
	/**
	 * 查询系统短信模板参数列表
	 *
	 * @param templateId 模板记录ID
	 * @param paramName 参数名称
	 * @param paramType 参数类型
	 * @return 系统短信模板参数集合
     */
	@Override
	public List<SysSmsTemplateParams> selectList(String templateId,String paramName,String paramType){
		return sysSmsTemplateParamsMapper.selectList(templateId,paramName,paramType);
	}
	
    /**
     * 新增系统短信模板参数
     * 
     * @param sysSmsTemplateParams 系统短信模板参数信息
     * @return 结果
     */
	@Override
	public boolean insert(SysSmsTemplateParams sysSmsTemplateParams){
		sysSmsTemplateParams.setTemplateParamId(StringUtils.genUUID());
		sysSmsTemplateParams.setCreatedAt(new Date());
	    return sysSmsTemplateParamsMapper.insert(sysSmsTemplateParams) > 0;
	}
	
	/**
     * 修改系统短信模板参数
     * 
     * @param sysSmsTemplateParams 系统短信模板参数信息
     * @return 结果
     */
	@Override
	public boolean update(SysSmsTemplateParams sysSmsTemplateParams){
		sysSmsTemplateParams.setUpdatedAt(new Date());
	    return sysSmsTemplateParamsMapper.updateById(sysSmsTemplateParams) > 0;
	}
	
	/**
     * 删除系统短信模板参数信息
     * 
     * @param id 系统短信模板参数ID
     * @return 结果
     */
	@Override
	public boolean deleteById(Long id){
	    return sysSmsTemplateParamsMapper.deleteById(id) > 0;
	}
	
	/**
     * 批量删除系统短信模板参数对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Long[] ids){
		return sysSmsTemplateParamsMapper.deleteByIds(ids) > 0;
	}
	
}
