package com.soar.system.service;

import com.soar.auth.service.IOperLogService;
import com.soar.system.domain.SysOperLog;

import java.util.List;

/**
 * 操作日志 服务层
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ISysOperLogService extends IOperLogService {

    /**
     * 新增操作日志
     *
     * @param operLog 操作日志对象
     */
    void insert(SysOperLog operLog);

    /**
     * 查询系统操作日志集合
     *
     * @param operLog 操作日志对象
     * @return 操作日志集合
     */
    List<SysOperLog> selectList(SysOperLog operLog);

    /**
     * 批量删除系统操作日志
     *
     * @param ids 需要删除的数据
     * @return 结果
     */
    int deleteByIds(Integer[] ids);

    /**
     * 查询操作日志详细
     *
     * @param operId 操作ID
     * @return 操作日志对象
     */
    SysOperLog selectById(Integer operId);

    /**
     * 清空操作日志
     */
    void clean();
}
