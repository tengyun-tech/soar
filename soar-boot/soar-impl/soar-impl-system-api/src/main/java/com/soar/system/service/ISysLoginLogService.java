package com.soar.system.service;

import com.soar.system.domain.SysLoginLog;

import java.util.List;

/**
 * 系统访问日志情况信息 服务层
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ISysLoginLogService {
    /**
     * 新增系统登录日志
     *
     * @param logininfor 访问日志对象
     */
    void insert(SysLoginLog logininfor);

    /**
     * 查询系统登录日志集合
     * @param ipaddr
     * @param userName
     * @param status
     * @return
     */
    List<SysLoginLog> selectList(String ipaddr, String userName, String status);

    /**
     * 批量删除系统登录日志
     *
     * @param ids 需要删除的登录日志ID
     * @return
     */
    int deleteByIds(Long[] ids);

    /**
     * 清空系统登录日志
     */
    void clean();
}
