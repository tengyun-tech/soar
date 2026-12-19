package com.soar.system.service.impl;

import com.soar.system.domain.SysLoginLog;
import com.soar.system.mapper.SysLoginLogMapper;
import com.soar.system.service.ISysLoginLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统访问日志情况信息 服务层处理
 *
 * @author apple
 * @date 2022/03/23
 */
@Service
public class SysLoginLogServiceImpl implements ISysLoginLogService {

    private final SysLoginLogMapper loginLogMapper;

    public SysLoginLogServiceImpl(SysLoginLogMapper loginLogMapper) {
        this.loginLogMapper = loginLogMapper;
    }

    /**
     * 新增系统登录日志
     *
     * @param login 访问日志对象
     */
    @Override
    public void insert(SysLoginLog login) {
        loginLogMapper.insert(login);
    }

    /**
     * 查询系统登录日志集合
     * @param ipaddr
     * @param userName
     * @param status
     * @return
     */
    @Override
    public List<SysLoginLog> selectList(String ipaddr, String userName, String status) {
        return loginLogMapper.selectList(ipaddr, userName, status);
    }

    /**
     * 批量删除系统登录日志
     *
     * @param ids 需要删除的登录日志ID
     * @return
     */
    @Override
    public int deleteByIds(Long[] ids) {
        return loginLogMapper.deleteByIds(ids);
    }

    /**
     * 清空系统登录日志
     */
    @Override
    public void clean() {
        loginLogMapper.clean();
    }
}
