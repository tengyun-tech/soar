package com.soar.system.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.soar.auth.utils.SecurityUtil;
import com.soar.core.exception.business.BusinessException;
import com.soar.sms.ISmsService;
import com.soar.sms.SmsResponse;
import com.soar.system.domain.SysSmsRecords;
import com.soar.system.domain.SysSmsTask;
import com.soar.system.domain.SysSmsTemplate;
import com.soar.system.mapper.SysSmsRecordsMapper;
import com.soar.system.mapper.SysSmsTaskMapper;
import com.soar.system.mapper.SysSmsTemplateMapper;
import com.soar.system.service.ISysSmsTaskService;
import com.soar.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统短信任务 服务层实现
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@Service
@Slf4j
public class SysSmsTaskServiceImpl implements ISysSmsTaskService {

	private final SysSmsTaskMapper sysSmsTaskMapper;

	private final SysSmsRecordsMapper sysSmsRecordsMapper;

	private final SysSmsTemplateMapper sysSmsTemplateMapper;

	private final ISmsService smsService;

	public SysSmsTaskServiceImpl(SysSmsTaskMapper sysSmsTaskMapper, SysSmsRecordsMapper sysSmsRecordsMapper,
		SysSmsTemplateMapper sysSmsTemplateMapper, ISmsService smsService) {
		this.sysSmsTaskMapper = sysSmsTaskMapper;
        this.sysSmsRecordsMapper = sysSmsRecordsMapper;
        this.sysSmsTemplateMapper = sysSmsTemplateMapper;
        this.smsService = smsService;
    }

	/**
     * 查询系统短信任务信息
     *
	 * @param id 系统短信任务ID
	 * @return 系统短信任务信息
     */
	@Override
	public SysSmsTask selectById(Long id){
	    return sysSmsTaskMapper.selectById(id);
	}
	
	/**
	 * 查询系统短信任务列表
	 *
	 * @param taskName 任务名称
	 * @param status 任务状态
	 * @return 系统短信任务集合
     */
	@Override
	public List<SysSmsTask> selectList(String taskName, String status){
		return sysSmsTaskMapper.selectList(taskName,status);
	}
	
    /**
     * 新增系统短信任务
     * 
     * @param sysSmsTask 系统短信任务信息
     * @return 结果
     */
	@Override
	public boolean insert(SysSmsTask sysSmsTask){
		sysSmsTask.setTaskId(StringUtils.genUUID());
		sysSmsTask.setCreatedAt(new Date());
		sysSmsTask.setStatus("0");
		sysSmsTask.setDelayedState("0");
	    return sysSmsTaskMapper.insert(sysSmsTask) > 0;
	}
	
	/**
     * 修改系统短信任务
     * 
     * @param sysSmsTask 系统短信任务信息
     * @return 结果
     */
	@Override
	public boolean update(SysSmsTask sysSmsTask){
		sysSmsTask.setUpdatedAt(new Date());
	    return sysSmsTaskMapper.updateById(sysSmsTask) > 0;
	}
	
	/**
     * 删除系统短信任务信息
     * 
     * @param id 系统短信任务ID
     * @return 结果
     */
	@Override
	public boolean deleteById(Long id){
	    return sysSmsTaskMapper.deleteById(id) > 0;
	}

	@Override
	@Transactional
	public boolean execById(Long id) {
		SysSmsTask sysSmsTask = sysSmsTaskMapper.selectById(id);
		if (sysSmsTask == null) {
			throw new BusinessException("短信任务不存在");
		}
		SysSmsTemplate sysSmsTemplate = sysSmsTemplateMapper.selectByTemplateId(sysSmsTask.getTemplateId());
		if (sysSmsTemplate == null) {
			throw new BusinessException("短信模板信息不存在");
		}
		String recipientPhone = sysSmsTask.getRecipientPhone();
		List<String> phoneList = Arrays.asList(recipientPhone.split(","));
		String templateParamsData = sysSmsTask.getTemplateParamsData();
		JSONArray jsonArray = JSONArray.parseArray(templateParamsData);
		String smsContent = getSmsContent(sysSmsTemplate.getContent(), jsonArray);
		List<Map<String, String>> dataParamList = new ArrayList<>(phoneList.size());
		if (!jsonArray.isEmpty()) {
			phoneList.forEach(item -> {
				Map<String, String> dataParamsMap = jsonArray.stream()
					.flatMap(obj -> ((JSONObject) obj).entrySet().stream())
					.collect(Collectors.toMap(
						Map.Entry::getKey,
						entry -> entry.getValue().toString()
					));
				dataParamList.add(dataParamsMap);
			});
		}


		int chunkSize = 100;
		for (int i = 0; i < phoneList.size(); i+=chunkSize) {
			int end = Math.min(i + chunkSize, phoneList.size());
			List<String> chunkPhoneList = phoneList.subList(i, end);
			List<Map<String, String>> chunkParamsList = dataParamList.subList(i, end);
			List<SmsResponse> smsResponseList= smsService.sendBatchMsg(sysSmsTemplate.getTemplateSn(), chunkPhoneList, chunkParamsList);
			if (smsResponseList == null) {
				throw new BusinessException("短信发送失败");
			}
			SmsResponse smsResponse = smsResponseList.get(0);
			for (String phoneNumber: phoneList) {
				SysSmsRecords sysSmsRecords = new SysSmsRecords();
				sysSmsRecords.setTaskId(sysSmsTask.getTaskId());
				sysSmsRecords.setTemplateId(sysSmsTask.getTemplateId());
				sysSmsRecords.setRecipientPhone(phoneNumber);
				sysSmsRecords.setContent(smsContent);
				sysSmsRecords.setStatus("10");
				sysSmsRecords.setBizId(smsResponse.getBizId());
				sysSmsRecords.setRequestId(smsResponse.getRequestId());
				sysSmsRecords.setCreatedBy(SecurityUtil.getUserId());
				sysSmsRecords.setCreateByName(SecurityUtil.getNickName());
				sysSmsRecords.setCreatedAt(new Date());
				sysSmsRecordsMapper.insert(sysSmsRecords);
			}
		}
		sysSmsTask.setStatus("1");
		sysSmsTask.setUpdatedBy(SecurityUtil.getUserId());
		sysSmsTask.setUpdateByName(SecurityUtil.getNickName());
		sysSmsTask.setUpdatedAt(new Date());
		sysSmsTaskMapper.updateById(sysSmsTask);
		return true;
	}

	private String getSmsContent(String templateContent, JSONArray paramsDataArray) {
		String content = templateContent;
		for (int i = 0; i < paramsDataArray.size(); i++) {
			JSONObject paramDataObject = paramsDataArray.getJSONObject(i);
			for (String key : paramDataObject.keySet()) {
				String value = paramDataObject.getString(key);
				content = content.replace("${"+key+"}", value);
			}
		}
		return content;
	}

	/**
     * 批量删除系统短信任务对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Long[] ids){
		return sysSmsTaskMapper.deleteByIds(ids) > 0;
	}
	
}
