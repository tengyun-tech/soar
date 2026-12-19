package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import com.soar.core.config.ProjectConfig;
import com.soar.core.utils.file.OssUtils;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.mapper.SysUserSettingMapper;
import com.soar.system.service.ISysUserSettingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 用户设置 服务层实现
 *
 * @author Tengyun Tech
 * @date 2024/02/06 20:57
 */
@Service
@Slf4j
public class SysUserSettingServiceImpl implements ISysUserSettingService {

    private final SysUserSettingMapper sysUserSettingMapper;

    public SysUserSettingServiceImpl(SysUserSettingMapper sysUserSettingMapper) {
        this.sysUserSettingMapper = sysUserSettingMapper;
    }

    /**
     * 查询用户设置信息
     *
     * @param id 用户设置ID
     * @return 用户设置信息
     */
    @Override
    public SysUserSetting selectById(Long id) {
        return sysUserSettingMapper.selectById(id);
    }

    /**
     * 根据UID查询用户配置
     *
     * @param userId 用户ID
     * @return com.soar.system.domain.SysUserSetting
     * @author Tengyun Tech
     * @date 2024/2/6 22:47
     */
    @Override
    public SysUserSetting selectByUserId(Long userId) {
        return sysUserSettingMapper.selectByUserId(userId);
    }

    /**
     * 查询用户设置列表
     *
     * @param userId  用户
     * @param favMenu 收藏的菜单
     * @param skin    系统皮肤
     * @return 用户设置集合
     */
    @Override
    public List<SysUserSetting> selectList(Long userId, String favMenu, String skin) {
        return sysUserSettingMapper.selectList(userId, favMenu, skin);
    }

    /**
     * 新增用户设置
     *
     * @param sysUserSetting 用户设置信息
     * @return 结果
     */
    @Override
    public boolean insert(SysUserSetting sysUserSetting) {
        if (sysUserSetting.getCreatedAt() == null) sysUserSetting.setCreatedAt(new Date());
        try {
            if (sysUserSetting.getCreatedBy() == null) sysUserSetting.setCreatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        sysUserSetting.setUpdatedAt(sysUserSetting.getCreatedAt());
        sysUserSetting.setUpdatedBy(sysUserSetting.getCreatedBy());
        return sysUserSettingMapper.insert(sysUserSetting) > 0;
    }

    /**
     * 修改用户设置
     *
     * @param sysUserSetting 用户设置信息
     * @return 结果
     */
    @Override
    public boolean update(SysUserSetting sysUserSetting) {
        sysUserSetting.setUpdatedAt(new Date());
        try {
            sysUserSetting.setUpdatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        return sysUserSettingMapper.updateById(sysUserSetting) > 0;
    }

    /**
     * 保存用户设置
     *
     * @param sysUserSetting 用户设置信息
     * @return 结果
     */
    @Override
    public boolean save(SysUserSetting sysUserSetting) {
        Long id = sysUserSetting.getId();
        if (StringUtils.isNotNull(id)) {
            return update(sysUserSetting);
        }
        //根据用户UID查询
        List<SysUserSetting> list = selectList(sysUserSetting.getUserId(), null, null);
        if (list != null && !list.isEmpty()) {
            sysUserSetting.setId(list.get(0).getId());
            return update(sysUserSetting);
        }
        return insert(sysUserSetting);
    }

    /**
     * 删除用户设置信息
     *
     * @param id 用户设置ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        return sysUserSettingMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除用户设置对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        return sysUserSettingMapper.deleteByIds(ids) > 0;
    }

    @Override
    public boolean favorite(Long userId, Long menuId, String menuName) {
        SysUserSetting setting = selectByUserId(userId);
        if (setting == null) {
            //首次设置
            setting = new SysUserSetting();
            setting.setUserId(userId);
        }
        if (StringUtils.isEmpty(setting.getFavMenu())) {
            setting.setFavMenu(String.valueOf(menuId));
            setting.setFavMenuName(menuName);
        } else {
            if (!setting.getFavMenu().contains(String.valueOf(menuId))) {
                //不存在，添加
                setting.setFavMenu(setting.getFavMenu() + "," + menuId);
                setting.setFavMenuName(setting.getFavMenuName() + "," + menuName);
            }
        }
        return save(setting);
    }

    public boolean unfavorite(Long userId, Long menuId, String menuName) {
        SysUserSetting setting = selectByUserId(userId);
        if (setting == null || StringUtils.isEmpty(setting.getFavMenu())) {
            return false;
        }
        String strUid = setting.getFavMenu() + ",";
        String strName = setting.getFavMenuName() + ",";
        if (!strUid.contains(String.valueOf(menuId))) {
            //不存在
            return false;
        }
        strUid = strUid.replace(menuId + ",", "");
        strName = strName.replace(menuName + ",", "");
        if (strUid.endsWith(",")) {
            //删除最后的逗号
            strUid = strUid.substring(0, strUid.length() - 1);
        }
        if (menuName.endsWith(",")) {
            menuName = menuName.substring(0, menuName.length() - 1);
        }
        setting.setFavMenu(strUid);
        setting.setFavMenuName(strName);
        return save(setting);
    }

    @Override
    public boolean saveTheme(Long userId, String theme) throws IOException {
        String name = OssUtils.upload(ProjectConfig.getProfile(), "user", theme, ".css");
        SysUserSetting setting = selectByUserId(userId);
        if (setting == null) {
            setting = new SysUserSetting();
            setting.setUserId(userId);
            setting.setTheme(name);
            insert(setting);
            return true;
        }
        setting.setTheme(name);
        update(setting);
        return true;
    }
}
