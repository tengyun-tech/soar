package com.soar.system.service.impl;

import com.soar.core.exception.business.BusinessException;
import com.soar.system.domain.SysSmsTemplate;
import com.soar.system.domain.SysSmsTemplateParams;
import com.soar.system.mapper.SysSmsTemplateMapper;
import com.soar.system.mapper.SysSmsTemplateParamsMapper;
import com.soar.system.service.ISysSmsTemplateService;
import com.soar.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 系统短信模板 服务层实现
 * 
 * @author houzx
 * @date 2024/09/10 11:35
 */
@Service
@Slf4j
public class SysSmsTemplateServiceImpl implements ISysSmsTemplateService {

	private final SysSmsTemplateMapper sysSmsTemplateMapper;
	private final SysSmsTemplateParamsMapper sysSmsTemplateParamsMapper;

	public SysSmsTemplateServiceImpl(SysSmsTemplateMapper sysSmsTemplateMapper, SysSmsTemplateParamsMapper sysSmsTemplateParamsMapper) {
		this.sysSmsTemplateMapper = sysSmsTemplateMapper;
        this.sysSmsTemplateParamsMapper = sysSmsTemplateParamsMapper;
    }

	/**
     * 查询系统短信模板信息
     *
	 * @param id 系统短信模板ID
	 * @return 系统短信模板信息
     */
	@Override
	public SysSmsTemplate selectById(Long id){
	    return sysSmsTemplateMapper.selectById(id);
	}

	/**
	 * 查询系统短信模板信息
	 *
	 * @param templateId 系统短信模板ID
	 * @return 系统短信模板信息
	 */
	@Override
	public SysSmsTemplate selectByTemplateId(String templateId) {
		return sysSmsTemplateMapper.selectByTemplateId(templateId);
	}

	/**
	 * 查询系统短信模板列表
	 *
	 * @param templateName 短信模板名称
	 * @param templateSn 短信模板编号
	 * @param status 模板状态
	 * @return 系统短信模板集合
     */
	@Override
	public List<SysSmsTemplate> selectList(String templateName,String templateSn,String status){
		return sysSmsTemplateMapper.selectList(templateName,templateSn,status);
	}
	
    /**
     * 新增系统短信模板
     * 
     * @param sysSmsTemplate 系统短信模板信息
     * @return 结果
     */
	@Override
	@Transactional
	public boolean insert(SysSmsTemplate sysSmsTemplate){
		sysSmsTemplate.setTemplateId(StringUtils.genUUID());
		sysSmsTemplate.setCreatedAt(new Date());
		saveTemplateParams(sysSmsTemplate, false);
	    return sysSmsTemplateMapper.insert(sysSmsTemplate) > 0;
	}
	
	/**
     * 修改系统短信模板
     * 
     * @param sysSmsTemplate 系统短信模板信息
     * @return 结果
     */
	@Override
	@Transactional
	public boolean update(SysSmsTemplate sysSmsTemplate){
		sysSmsTemplate.setUpdatedAt(new Date());
		saveTemplateParams(sysSmsTemplate, true);
	    return sysSmsTemplateMapper.updateById(sysSmsTemplate) > 0;
	}

	/**
     * 删除系统短信模板信息
     * 
     * @param id 系统短信模板ID
     * @return 结果
     */
	@Override
	@Transactional
	public boolean deleteById(Long id){
		SysSmsTemplate sysSmsTemplate = sysSmsTemplateMapper.selectById(id);
		if (sysSmsTemplate == null) {
			throw new BusinessException("记录不存在");
		}
		sysSmsTemplateMapper.deleteById(id);
		sysSmsTemplateParamsMapper.deleteByTemplateId(sysSmsTemplate.getTemplateId());
		return true;
	}
	
	/**
     * 批量删除系统短信模板对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	@Transactional
	public boolean deleteByIds(Long[] ids){
		for (Long id: ids) {
			sysSmsTemplateMapper.deleteById(id);
		}
		return true;
	}

	/**
	 * 保存模板参数信息
	 * @param sysSmsTemplate 短信模板
	 * @param isUpdate 是否未更新操作
	 */
	private void saveTemplateParams(SysSmsTemplate sysSmsTemplate, boolean isUpdate) {
		if (isUpdate) {
			sysSmsTemplateParamsMapper.deleteByTemplateId(sysSmsTemplate.getTemplateId());
		}
		ArrayList<String> variables = extractVariables(sysSmsTemplate.getContent());
		if (!CollectionUtils.isEmpty(variables)) {
			for (String variable : variables) {
				SysSmsTemplateParams templateParams = new SysSmsTemplateParams();
				templateParams.setTemplateParamId(StringUtils.genUUID());
				templateParams.setTemplateId(sysSmsTemplate.getTemplateId());
				templateParams.setParamName(variable);
				templateParams.setParamType("String");
				templateParams.setCreatedBy(sysSmsTemplate.getCreatedBy());
				templateParams.setCreateByName(sysSmsTemplate.getCreateByName());
				templateParams.setCreatedAt(new Date());
				sysSmsTemplateParamsMapper.insert(templateParams);
			}
		}
	}

	/**
	 * 获取参数变量
	 * @param text 带解析内容
	 * @return 解析参数列表
	 */
	private ArrayList<String> extractVariables(String text) {
		ArrayList<String> variables = new ArrayList<>();
		Pattern pattern = Pattern.compile("\\$\\{([^}]*)\\}");
		Matcher matcher = pattern.matcher(text);
		while (matcher.find()) {
			variables.add(matcher.group(1)); // 添加去掉${}后的变量名
		}
		return variables;
	}
	
}
