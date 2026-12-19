package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysMenuAccess;
import com.soar.system.mapper.SysMenuAccessMapper;
import com.soar.system.service.ISysMenuAccessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 菜单访问 服务层实现
 *
 * @author Tengyun Tech
 * @date 2024/02/06 20:55
 */
@Service
@Slf4j
public class SysMenuAccessServiceImpl implements ISysMenuAccessService {

    private final SysMenuAccessMapper sysMenuAccessMapper;

    public SysMenuAccessServiceImpl(SysMenuAccessMapper sysMenuAccessMapper) {
        this.sysMenuAccessMapper = sysMenuAccessMapper;
    }

    /**
     * 查询菜单访问信息
     *
     * @param id 菜单访问ID
     * @return 菜单访问信息
     */
    @Override
    public SysMenuAccess selectById(Long id) {
        return sysMenuAccessMapper.selectById(id);
    }

    /**
     * 查询菜单访问列表
     *
     * @param userId  用户
     * @param menuId 菜单UID
     * @return 菜单访问集合
     */
    @Override
    public List<SysMenuAccess> selectList(Long userId, Long menuId) {
        return sysMenuAccessMapper.selectList(userId, menuId);
    }

    /**
     * 新增菜单访问
     *
     * @param sysMenuAccess 菜单访问信息
     * @return 结果
     */
    @Override
    public boolean insert(SysMenuAccess sysMenuAccess) {
        if (sysMenuAccess.getCreatedAt() == null) sysMenuAccess.setCreatedAt(new Date());
        try {
            if (sysMenuAccess.getCreatedBy() == null) sysMenuAccess.setCreatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        sysMenuAccess.setUpdatedAt(sysMenuAccess.getCreatedAt());
        sysMenuAccess.setUpdatedBy(sysMenuAccess.getCreatedBy());
        //根据用户和菜单UID查询
        List<SysMenuAccess> list = sysMenuAccessMapper.selectList(sysMenuAccess.getUserId(), sysMenuAccess.getMenuId());
        if (list != null && !list.isEmpty()) {
            SysMenuAccess access = list.get(0);
            access.setQuantity(access.getQuantity() + 1);
            return update(access);
        }
        sysMenuAccess.setQuantity(1L);
        return sysMenuAccessMapper.insert(sysMenuAccess) > 0;
    }

    /**
     * 修改菜单访问
     *
     * @param sysMenuAccess 菜单访问信息
     * @return 结果
     */
    @Override
    public boolean update(SysMenuAccess sysMenuAccess) {
        sysMenuAccess.setUpdatedAt(new Date());
        try {
            sysMenuAccess.setUpdatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        return sysMenuAccessMapper.updateById(sysMenuAccess) > 0;
    }

    /**
     * 保存菜单访问
     *
     * @param sysMenuAccess 菜单访问信息
     * @return 结果
     */
    @Override
    public boolean save(SysMenuAccess sysMenuAccess) {
        Long id = sysMenuAccess.getId();
        if (StringUtils.isNotNull(id)) {
            return update(sysMenuAccess);
        }
        return insert(sysMenuAccess);
    }

    /**
     * 删除菜单访问信息
     *
     * @param id 菜单访问ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        return sysMenuAccessMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除菜单访问对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        return sysMenuAccessMapper.deleteByIds(ids) > 0;
    }

    @Override
    public List<SysMenuAccess> frequently(Long userId) {
        return sysMenuAccessMapper.frequently(userId);
    }
}
