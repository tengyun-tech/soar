package com.soar.system.mapper;

import com.soar.system.domain.SysLoginLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统访问日志情况信息 数据层
 *
 * @author apple
 * @date 2022/03/23
 */
@Mapper
public interface SysLoginLogMapper {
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
    List<SysLoginLog> selectList(@Param("ipaddr") String ipaddr, @Param("userName") String userName, @Param("status") String status);

    /**
     * 批量删除系统登录日志
     *
     * @param ids 需要删除的登录日志ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

    /**
     * 清空系统登录日志
     *
     * @return 结果
     */
    int clean();
}
