package com.soar.system.service;


import com.soar.common.model.TreeData;
import com.soar.system.domain.SysDept;

import java.util.List;

/**
 * 部门管理 服务层
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ISysDeptService {
    /**
     * 查询部门管理数据
     *
     * @param orgId    机构ID
     * @param parentId 上级ID
     * @param deptCode 科室编码
     * @param deptName 科室名称
     * @param delFlag  删除标志
     * @param status   状态
     * @return java.util.List<com.soar.system.domain.SysDept>
     * @author Tengyun Tech
     * @date 2024/2/28 09:51
     */
    List<SysDept> selectList(Long orgId, Long parentId, String deptCode, String deptName, Integer delFlag, Integer status);

    /**
     * 查询部门是否存在用户
     *
     * @param deptId 部门ID
     * @return 结果 true 存在 false 不存在
     */
    boolean checkDeptExistUser(Long deptId);

    /**
     * 检查是否有下级部门
     *
     * @param parentId 上级部门UID
     * @return 结果
     */
    boolean hasChildDept(Long parentId);

    /**
     * 检查科室编码是否唯一
     *
     * @param id
     * @param deptCode
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/8 10:53
     */
    boolean checkDeptCodeUnique(Long id, String deptCode);

    /**
     * 校验部门名称是否唯一
     *
     * @param id       当前数据ID
     * @param parentId 上级UID
     * @param deptName 部门名称
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/8 10:53
     */
    boolean checkDeptNameUnique(Long id, Long parentId, String deptName);

    /**
     * 根据部门ID查询信息
     *
     * @param id 部门ID
     * @return 部门信息
     */
    SysDept selectById(Long id);

    /**
     * 根据部门编码查询
     *
     * @param deptCode 科室代码
     * @return java.util.List<com.soar.system.domain.SysDept>
     * @author apple
     * @date 2023/4/3 14:45
     */
    List<SysDept> selectByCode(String deptCode);

    /**
     * 新增保存部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    boolean insert(SysDept dept);

    /**
     * 修改保存部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    boolean update(SysDept dept);

    /**
     * 删除部门管理信息
     *
     * @param id    部门ID
     * @param force true-彻底删除,false-逻辑删除
     * @return 结果
     */
    boolean deleteById(Long id, boolean force);

    /**
     * 删除部门
     *
     * @param ids   部门id
     * @param force true-彻底删除,false-逻辑删除
     * @return 结果
     */
    boolean deleteByIds(Long[] ids, boolean force);

    /**
     * 查询子部门
     *
     * @param parentId
     * @return java.util.List<com.soar.system.domain.SysDept>
     * @author Tengyun Tech
     * @date 2024/1/22 22:16
     */
    List<SysDept> selectChildren(Long parentId);

    /**
     * 查询部门表格树
     *
     * @param orgId    机构ID
     * @param parentId 上级UID
     * @param deptCode 部门编码
     * @param deptName 部门名称
     * @param delFlag  删除标志
     * @param status   状态
     * @return java.util.List<com.soar.system.domain.SysDept>
     * @author Tengyun Tech
     * @date 2024/2/28 09:55
     */

    List<SysDept> deptTreeTableData(Long orgId, Long parentId, String deptCode, String deptName, Integer delFlag, Integer status);


    /**
     * 查询部门树
     *
     * @return 结果
     */
    List<TreeData> deptTreeSelectData();

    /**
     * 查询下级部门
     *
     * @param deptId 部门ID
     * @param level   层级数,0-所有,>0-层级数
     * @return java.util.List<com.soar.system.domain.SysDept>
     * @author apple
     * @date 2023/4/3 11:59
     */
    List<SysDept> children(Long deptId, Integer level);

    /**
     * 构造树形结构
     *
     * @param list
     * @param label
     * @param value
     * @return java.util.List<com.soar.core.domain.TreeData>
     * @author apple
     * @date 2023/7/16 14:29
     */
    List<TreeData> getTreeData(List<SysDept> list, String label, String value);

    /**
     * 根据父节点的ID获取所有子节点
     *
     * @param list 分类表
     * @return String
     */
    List<SysDept> buildTreeTableData(List<SysDept> list);
}
