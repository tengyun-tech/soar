package com.soar.system.service.impl;

import com.soar.common.model.TreeData;
import com.soar.core.exception.business.BusinessException;
import com.soar.util.PathUtil;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysMenu;
import com.soar.system.mapper.SysMenuMapper;
import com.soar.system.service.ISysMenuService;
import com.soar.system.vo.MenuVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 菜单 业务层处理
 *
 * @author apple
 * @date 2022/03/23
 */
@Service
@Slf4j
public class SysMenuServiceImpl implements ISysMenuService {
    private final SysMenuMapper menuMapper;

    public SysMenuServiceImpl(SysMenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }


    @Override
    @Cacheable(value = "SysMenuServiceImpl", keyGenerator = "customKeyGenerator")
    public List<MenuVo> selectList() {
        List<SysMenu> menus = menuMapper.selectMenuNormalAll();
        return buildMenuTree(menus);
    }

    @Override
    @Cacheable(value = "SysMenuServiceImpl", condition = "#isAdmin==true", keyGenerator = "customKeyGenerator")
    public List<MenuVo> selectByUser(Long userId, boolean isAdmin) {
        // 管理员显示所有菜单信息
        if (isAdmin) {
            return selectMenuNormalAll();
        }
        return selectMenusByUserId(userId);
    }

    @Override
    public List<SysMenu> permissionsByUser(Long userId) {
        return menuMapper.permissionsByUser(userId);
    }

    @Override
    public List<SysMenu> selectByUser(Long userId) {
        if (userId == null) {
            return menuMapper.selectMenuNormalAll();
        }
        return menuMapper.selectMenusByUserId(userId);
    }

    @Override
    public List<MenuVo> selectMenuNormalAll() {
        List<SysMenu> menus = menuMapper.selectMenuNormalAll();
        return buildMenuTree(menus);
    }

    public List<MenuVo> selectMenusByUserId(Long userId) {
        return buildMenuTree(menuMapper.selectMenusByUserId(userId));
    }

    @Override
    public Set<String> selectPermsByUserId(Long userId) {
        List<String> perms = menuMapper.selectPermsByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (String perm : perms) {
            if (StringUtils.isNotEmpty(perm)) {
                permsSet.addAll(Arrays.asList(perm.trim().split(",")));
            }
        }
        return permsSet;
    }

    @Override
    public Set<String> selectPermsByUser(Long userId, boolean isAdmin) {
        if (isAdmin) {
            Set<String> permsSet = new HashSet<>();
            permsSet.add("*:*:*");
            return permsSet;
        }
        return selectPermsByUserId(userId);
    }

    @Override
    @Cacheable(value = "SysMenuServiceImpl", keyGenerator = "customKeyGenerator")
    public List<TreeData> menuTreeData() {
        List<SysMenu> sysMenus = menuMapper.selectMenuAll();
        return getTreeData(sysMenus);
    }

    @Override
    @Cacheable(value = "SysMenuServiceImpl", keyGenerator = "customKeyGenerator")
    public List<TreeData> menuTreeSelectData() {
        List<SysMenu> sysMenus = menuMapper.selectMenuNormalAll();
        return getTreeData(sysMenus);
    }

    @Override
    @CacheEvict(value = "SysMenuServiceImpl", allEntries = true)
    public boolean insert(SysMenu menu) {
        if (!checkMenuNameUnique(menu.getId(), menu.getParentId(), menu.getMenuName())) {
            throw new BusinessException("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        if (menu.getId() == null) {
            menu.setId(IdUtils.nextId());
        }
        return menuMapper.insert(menu) > 0;
    }

    @Override
    @CacheEvict(value = "SysMenuServiceImpl", allEntries = true)
    public boolean update(SysMenu menu) {
        return menuMapper.update(menu) > 0;
    }

    @Override
    @CacheEvict(value = "SysMenuServiceImpl", allEntries = true)
    public boolean deleteByIds(Long[] ids) {
        return menuMapper.deleteByIds(ids) > 0;
    }

    @Override
    @CacheEvict(value = "SysMenuServiceImpl", allEntries = true)
    public void deleteById(Long id) {
        menuMapper.deleteById(id);
    }

    @Override
    @Cacheable(value = "SysMenuServiceImpl", keyGenerator = "customKeyGenerator")
    public List<SysMenu> menuTreeTableData(String menuName) {
        List<SysMenu> sysMenus = menuMapper.selectList(menuName, null);
        return buildTreeTableData(sysMenus);
    }

    @Override
    @Cacheable(value = "SysRoleMenuServiceImpl", keyGenerator = "customKeyGenerator")
    public Map<String, Object> roleMenuTreeData(Long roleId) {
        Map<String, Object> map = new HashMap<>(2);
        map.put("treeData", menuTreeData());
        if (roleId!=null) {
            map.put("checked", menuMapper.selectMenuTree(roleId));
        }
        return map;
    }

    /**
     * 校验菜单名称是否唯一
     *
     * @param id       菜单ID
     * @param parentId 上级ID
     * @param menuName 菜单名称
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2024/1/30 15:40
     */
    @Override
    public boolean checkMenuNameUnique(Long id, Long parentId, String menuName) {
        long menuId = StringUtils.isNull(id) ? -1L : id;
        List<SysMenu> menuList = menuMapper.checkMenuNameUnique(menuName, parentId);
        if (menuList != null) {
            for (SysMenu sysMenu : menuList) {
                if (StringUtils.isNotNull(sysMenu) && sysMenu.getId() != menuId) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public List<SysMenu> selectByFrequency(Long userId, Integer quantity) {
        return menuMapper.selectByFrequency(userId, quantity);
    }

    @Override
    public List<SysMenu> selectByUrl(String url) {
        return menuMapper.selectByUrl(url);
    }

    /**
     * 根据父节点的ID获取所有子节点
     *
     * @param list 分类表
     * @return String
     */
    private List<MenuVo> buildMenuTree(List<SysMenu> list) {
        List<MenuVo> returnList = new ArrayList<>();

        Map<Long, MenuVo> map = new HashMap<>();
        //转成map
        for (SysMenu t : list) {
            map.put(t.getId(), MenuVo.from(t));
        }
        //编译map，构造树形结构
        for (Long key : map.keySet()) {
            MenuVo vo = map.get(key);
            if (vo.getParentId() == null || vo.getParentId() == 0) {
                //第一级菜单
                returnList.add(vo);
            } else {
                try {
                    MenuVo pvo = map.get(vo.getParentId());
                    if (pvo != null) {
                        fixAbsPath(vo, pvo.getPath());
                        pvo.addChildren(vo);
                    } else {
                        //没有父节点，当成第一级处理
                        returnList.add(vo);
                    }
                } catch (Exception e) {
                    log.error("id: {} name: {} parentId: {}", vo.getId(), vo.getName(), vo.getParentId(), e);
                }
            }
        }
        //排序
        orderMenu(returnList);

        return returnList;
    }

    private void fixAbsPath(MenuVo vo, String rootPath) {
        if (!vo.getPath().startsWith("/")) {
            //不是绝对路径，需要拼接父级菜单的地址
            vo.setPath(PathUtil.join(rootPath, vo.getPath()));
            //如果有下级节点，需要同时给下级节点拼接地址
            if (vo.getChildren() != null && !vo.getChildren().isEmpty()) {
                for (MenuVo vo1 : vo.getChildren()) {
                    fixAbsPath(vo1, rootPath);
                }
            }
        }
    }

    private void orderMenu(List<MenuVo> menus) {
        Collections.sort(menus);
        for (MenuVo v : menus) {
            if (v.getChildren() != null && !v.getChildren().isEmpty()) {
                orderMenu(v.getChildren());
            }
        }
    }

    private List<TreeData> getTreeData(List<SysMenu> list) {
        //构造map
        Map<String, TreeData> map = new HashMap<>();
        for (SysMenu t : list) {
            TreeData treeData = new TreeData();
            treeData.setId(t.getId());
            treeData.setLabel(t.getMenuName());
            treeData.setValue(t.getId() == null ? null : String.valueOf(t.getId()));
            treeData.setCode(t.getUrl());
            treeData.setOrderNum(t.getOrderNum());
            treeData.setParent(String.valueOf(t.getParentId()));
            treeData.setData(t);
            map.put(String.valueOf(t.getId()), treeData);
        }

        List<TreeData> returnList = new ArrayList<>();
        for (String key : map.keySet()) {
            TreeData item = map.get(key);
            TreeData parent = null;
            if (item.getParent() != null && map.containsKey(item.getParent())) {
                parent = map.get(item.getParent());
            }
            if (parent == null) {
                //没有上级，直接加入返回列表
                returnList.add(item);
                continue;
            }
            parent.addChild(item);
        }
        orderTreeData(returnList);
        return returnList;
    }

    private void orderTreeData(List<TreeData> list) {
        Collections.sort(list);
        for (TreeData v : list) {
            if (v.getChildren() != null && !v.getChildren().isEmpty()) {
                orderTreeData(v.getChildren());
            }
        }
    }


    /**
     * 根据父节点的ID获取所有子节点
     *
     * @param list 分类表
     * @return String
     */
    private List<SysMenu> buildTreeTableData(List<SysMenu> list) {
        Map<Long, SysMenu> map = new HashMap<>();
        for (SysMenu t : list) {
            map.put(t.getId(), t);
        }
        List<SysMenu> returnList = new ArrayList<>();
        for (SysMenu t : list) {
            if (t.getParentId() != null && map.containsKey(t.getParentId())) {
                SysMenu parent = map.get(t.getParentId());
                if (parent != null) {
                    parent.addChild(t);
                    continue;
                }
            }
            //没有父节点的视为根节点
            returnList.add(t);
        }
        return returnList;
    }

    @Override
    public SysMenu selectById(Long id) {
        return menuMapper.selectById(id);
    }

}
