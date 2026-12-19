package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import org.springframework.stereotype.Service;
import com.soar.util.StringUtils;
import com.soar.system.mapper.SysOrgMapper;
import com.soar.system.domain.SysOrg;
import com.soar.system.service.ISysOrgService;

import java.util.Date;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

/**
 * 系统机构 服务层实现
 *
 * @author admin
 * @date 2026/03/28 09:52
 */
@Service
@Slf4j
public class SysOrgServiceImpl implements ISysOrgService {

    private final SysOrgMapper sysOrgMapper;

    public SysOrgServiceImpl(SysOrgMapper sysOrgMapper) {
        this.sysOrgMapper = sysOrgMapper;
    }

    /**
     * 查询系统机构信息
     *
     * @param id 系统机构ID
     * @return 系统机构信息
     */
    @Override
    public SysOrg selectById(Long id) {
        return sysOrgMapper.selectById(id);
    }

    /**
     * 查询系统机构列表
     *
     * @param orgCode  机构编码
     * @param orgName  机构名称
     * @param parentId 上级机构
     * @param level    层级，从1开始
     * @param status   启用/禁用
     * @return 系统机构集合
     */
    @Override
    public List<SysOrg> selectList(String orgCode, String orgName, Long parentId, Integer level, Integer status) {
        return sysOrgMapper.selectList(orgCode, orgName, parentId, level, status);
    }

    /**
     * 新增系统机构
     *
     * @param sysOrg 系统机构信息
     * @return 结果
     */
    @Override
    public boolean insert(SysOrg sysOrg) {
        if (sysOrg.getCreatedAt() == null) sysOrg.setCreatedAt(new Date());
        try {
            if (sysOrg.getCreatedBy() != null) sysOrg.setCreatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        setLevel(sysOrg);
        sysOrg.setUpdatedAt(sysOrg.getCreatedAt());
        sysOrg.setUpdatedBy(sysOrg.getCreatedBy());
        return sysOrgMapper.insert(sysOrg) > 0;
    }

    /**
     * 修改系统机构
     *
     * @param sysOrg 系统机构信息
     * @return 结果
     */
    @Override
    public boolean update(SysOrg sysOrg) {
        sysOrg.setUpdatedAt(new Date());
        try {
            if (sysOrg.getUpdatedBy() != null) {
                sysOrg.setUpdatedBy(SecurityUtil.getUserId());
            }
        } catch (Exception e) {
            log.error("未登录");
        }
        setLevel(sysOrg);
        return sysOrgMapper.updateById(sysOrg) > 0;
    }

    private void setLevel(SysOrg sysOrg) {
        int curLevel = 0;
        //计算层级
        if (sysOrg.getParentId() != null) {
            SysOrg p = sysOrgMapper.selectById(sysOrg.getParentId());
            if (p != null) {
                curLevel = p.getLevel() == null ? 0 : p.getLevel();
            }
        }
        sysOrg.setLevel(curLevel + 1);
    }

    /**
     * 保存系统机构
     *
     * @param sysOrg 系统机构信息
     * @return 结果
     */
    @Override
    public boolean save(SysOrg sysOrg) {
        if (StringUtils.isNotNull(sysOrg.getId())) {
            return update(sysOrg);
        }
        return insert(sysOrg);
    }

    /**
     * 删除系统机构信息
     *
     * @param id 系统机构ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        return sysOrgMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除系统机构对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        return sysOrgMapper.deleteByIds(ids) > 0;
    }

}
