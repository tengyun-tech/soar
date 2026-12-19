package com.soar.system.vo;

import com.soar.system.domain.SysMenu;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 路由菜单
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@Schema(description = "路由菜单")
public class MenuVo implements Comparable<MenuVo>, Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Long parentId;
    /**
     * 请求url
     */
    @Schema(description = "请求url")
    private String path;
    /**
     * 对应组件
     */
    @Schema(description = "对应组件")
    private String component;
    /**
     * 目标方式
     */
    @Schema(description = "目标方式")
    private String target;
    /**
     * 父级菜单重定向地址
     */
    @Schema(description = "父级菜单重定向地址")
    private String redirect;
    /**
     * 路由名称
     */
    @Schema(description = "路由名称")
    private String name;
    /**
     * 路由附带内容
     */
    @Schema(description = "路由附带内容")
    private MetaVo meta;
    /**
     * 是否显示
     */
    @Schema(description = "是否显示")
    private boolean visible;
    private Integer orderNum;
    /**
     * 子路由
     */
    @Schema(description = "子路由")
    private List<MenuVo> children;

    public void addChildren(MenuVo vo) {
        if (children == null) {
            children = new ArrayList<>();
        }
        children.add(vo);
    }

    @Override
    public int compareTo(MenuVo o) {
        if (this.getOrderNum() == null || o.getOrderNum() == null) {
            return 0;
        }
        return this.getOrderNum() - o.getOrderNum();
    }

    public static MenuVo from(SysMenu menu){
        MetaVo metaVo = new MetaVo();
        metaVo.setIcon(menu.getIcon());
        metaVo.setTitle(menu.getMenuName());

        MenuVo menuVo = new MenuVo();
        menuVo.setId(menu.getId());
        menuVo.setParentId(menu.getParentId());
        menuVo.setName(String.valueOf(menu.getId()));
        menuVo.setComponent(menu.getComponent());
        menuVo.setTarget(menu.getTarget());
        menuVo.setPath(menu.getUrl());
        menuVo.setRedirect(menu.getRedirect());
        menuVo.setMeta(metaVo);
        menuVo.setOrderNum(menu.getOrderNum());
        menuVo.setVisible(!"F".equals(menu.getMenuType()) && menu.getVisible());
        return menuVo;
    }
}
