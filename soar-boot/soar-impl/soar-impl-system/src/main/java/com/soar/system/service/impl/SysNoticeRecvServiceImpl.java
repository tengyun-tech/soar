package com.soar.system.service.impl;

import com.soar.util.StringUtils;
import com.soar.system.domain.SysNoticeRecv;
import com.soar.system.mapper.SysNoticeRecvMapper;
import com.soar.system.service.ISysNoticeRecvService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统通知接收人 服务层实现
 *
 * @author apple
 * @date 2023/05/27 16:35
 */
@Service
public class SysNoticeRecvServiceImpl implements ISysNoticeRecvService {

    private final SysNoticeRecvMapper sysNoticeRecvMapper;

    public SysNoticeRecvServiceImpl(SysNoticeRecvMapper sysNoticeRecvMapper) {
        this.sysNoticeRecvMapper = sysNoticeRecvMapper;
    }

    /**
     * 查询系统通知接收人信息
     *
     * @param id 系统通知接收人ID
     * @return 系统通知接收人信息
     */
    @Override
    public SysNoticeRecv selectById(Long id) {
        return sysNoticeRecvMapper.selectById(id);
    }

    /**
     * 查询系统通知接收人列表
     *
     * @param notice 通知ID
     * @param userId    用户编号
     * @return 系统通知接收人集合
     */
    @Override
    public List<SysNoticeRecv> selectList(Long notice, Long userId) {
        return sysNoticeRecvMapper.selectList(notice, userId);
    }

    /**
     * 新增系统通知接收人
     *
     * @param sysNoticeRecv 系统通知接收人信息
     * @return 结果
     */
    @Override
    public boolean insert(SysNoticeRecv sysNoticeRecv) {
        return sysNoticeRecvMapper.insert(sysNoticeRecv) > 0;
    }

    /**
     * 修改系统通知接收人
     *
     * @param sysNoticeRecv 系统通知接收人信息
     * @return 结果
     */
    @Override
    public boolean update(SysNoticeRecv sysNoticeRecv) {
        return sysNoticeRecvMapper.updateById(sysNoticeRecv) > 0;
    }

    /**
     * 保存系统通知接收人
     *
     * @param sysNoticeRecv 系统通知接收人信息
     * @return 结果
     */
    @Override
    public boolean save(SysNoticeRecv sysNoticeRecv) {
        Long id = sysNoticeRecv.getId();
        int rows = 0;
        if (StringUtils.isNotNull(id)) {
            rows = sysNoticeRecvMapper.updateById(sysNoticeRecv);
        } else {
            rows = sysNoticeRecvMapper.insert(sysNoticeRecv);
        }
        return rows > 0;
    }

    /**
     * 删除系统通知接收人信息
     *
     * @param id 系统通知接收人ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        return sysNoticeRecvMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除系统通知接收人对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean batchDelete(Long[] ids) {
        return sysNoticeRecvMapper.batchDelete(ids) > 0;
    }

    /**
     * 根据通知公告ID删除接收人
     *
     * @param notice 通知公告ID
     * @return 删除条数
     * @author apple
     * @date 2023/5/28 23:28
     */
    @Override
    public int deleteByNotice(Long notice) {
        return sysNoticeRecvMapper.deleteByNotice(notice);
    }
}
