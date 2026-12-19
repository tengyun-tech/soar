package com.soar.system.service.impl;

import com.soar.util.StringUtils;
import com.soar.crypto.cipher.SM2Util;
import com.soar.system.domain.SysApp;
import com.soar.system.mapper.SysAppMapper;
import com.soar.system.service.ISysAppService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 应用程序 服务层实现
 * 
 * @author Tengyun Tech
 * @date 2022-06-29
 */
@Service
public class SysAppServiceImpl implements ISysAppService {

	private final SysAppMapper sysAppMapper;
	public SysAppServiceImpl(SysAppMapper sysAppMapper) {
		this.sysAppMapper = sysAppMapper;
	}

	/**
     * 查询应用程序信息
     *
	 * @param id 应用程序ID
	 * @return 应用程序信息
     */
	@Override
	public SysApp selectById(Long id){
	    return sysAppMapper.selectById(id);
	}
	
	/**
	 * 查询应用程序列表
	 *
	 * @param sysApp 应用程序
	 * @return 应用程序集合
     */
	@Override
	public List<SysApp> selectList(SysApp sysApp){
		return sysAppMapper.selectList(sysApp);
	}
	
    /**
     * 新增应用程序
     * 
     * @param sysApp 应用程序信息
     * @return 结果
     */
	@Override
	public boolean insert(SysApp sysApp){
		checkKey(sysApp);
	    return sysAppMapper.insert(sysApp) > 0;
	}
	
	/**
     * 修改应用程序
     * 
     * @param sysApp 应用程序信息
     * @return 结果
     */
	@Override
	public boolean update(SysApp sysApp){
		checkKey(sysApp);
	    return sysAppMapper.updateById(sysApp) > 0;
	}
	
	/**
     * 保存应用程序
     * 
     * @param sysApp 应用程序信息
     * @return 结果
     */
	@Override
	public boolean save(SysApp sysApp){
	    Long id = sysApp.getId();
		int rows = 0;
		if (StringUtils.isNotNull(id)){
		    rows = sysAppMapper.updateById(sysApp);
		}
		else{
		    rows = sysAppMapper.insert(sysApp);
		}
		return rows > 0;
	}
	
	/**
     * 删除应用程序信息
     * 
     * @param id 应用程序ID
     * @return 结果
     */
	@Override
	public boolean deleteById(Long id){
	    return sysAppMapper.deleteById(id) > 0;
	}
	
	/**
     * 批量删除应用程序对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Long[] ids){
		return sysAppMapper.deleteByIds(ids) > 0;
	}


	/**
	 * 查询应用程序信息
	 *
	 * @param appid
	 * @return 应用程序信息
	 */
	@Override
	public SysApp selectByAppid(String appid){
		return sysAppMapper.selectByAppid(appid);
	}

	@Override
	public Map<String, String> genkey() {
		String[] pair = SM2Util.genKeyPair();
		Map<String, String> data = new HashMap<>();
		data.put("prikey", pair[0]);
		data.put("pubkey", pair[1]);
		return data;
	}

	private void checkKey(SysApp sysApp){
		if(StringUtils.isEmpty(sysApp.getAppid())){
			sysApp.setAppid(StringUtils.randomStr(16).toUpperCase());
		}
		if(StringUtils.isEmpty(sysApp.getAppkey())){
			sysApp.setAppkey(StringUtils.randomStr(32).toUpperCase());
		}
		if(StringUtils.isEmpty(sysApp.getPlatprikey()) || StringUtils.isEmpty(sysApp.getPlatpubkey())){
			String[] pair = SM2Util.genKeyPair();
			sysApp.setPlatprikey(pair[0]);
			sysApp.setPlatpubkey(pair[1]);
		}
		if(StringUtils.isEmpty(sysApp.getPrikey()) || StringUtils.isEmpty(sysApp.getPubkey())){
			String[] pair = SM2Util.genKeyPair();
			sysApp.setPrikey(pair[0]);
			sysApp.setPubkey(pair[1]);
		}
	}
}
