package com.soar.system.mapper;

import com.soar.system.domain.SysDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部门管理 数据层
 *
 * @author apple
 * @date 2022/03/23
 */
@Mapper
public interface SysDeptMapper {
    /**
     * 查询部门管理数据
     *
     * @param orgId    机构ID
     * @param parentId 上级UID
     * @param deptCode 科室编码
     * @param deptName 科室名称
     * @param delFlag  删除标志
     * @param status   状态
     */
    List<SysDept> selectList(@Param("orgId") Long orgId, @Param("parentId") Long parentId, @Param("deptCode") String deptCode,
                             @Param("deptName") String deptName, @Param("delFlag") Integer delFlag,
                             @Param("status") Integer status);

    /**
     * 查询部门是否存在用户
     *
     * @param id 部门ID
     * @return 结果
     */
    int checkDeptExistUser(Long id);

    /**
     * 查询是否有下级部门
     *
     * @param parentId 上级部门UID
     * @return 结果
     */
    int hasChildDept(Long parentId);

    /**
     * 检查部门编码是否唯一
     *
     * @param deptCode 部门编码
     * @return String
     * @author Tengyun Tech
     * @date 2024/2/28 09:40
     */
    List<SysDept> checkDeptCodeUnique(@Param("deptCode") String deptCode);

    /**
     * 校验部门名称是否唯一
     *
     * @param deptName 部门名称
     * @param parentId 父部门ID
     * @return 结果
     */
    List<SysDept> checkDeptNameUnique(@Param("deptName") String deptName, @Param("parentId") Long parentId);

    /**
     * 根据部门ID查询信息
     *
     * @param id 部门ID
     * @return 部门信息
     */
    SysDept selectById(Long id);

    /**
     * 根据祖级查询子部门
     *
     * @param ancestors
     * @return java.util.List<com.soar.system.domain.SysDept>
     * @author apple
     * @date 2023/4/3 14:23
     */
    List<SysDept> selectDeptByAncestor(String ancestors);

    /**
     * 根据部门编码查询
     *
     * @param deptCode
     * @return java.util.List<com.soar.system.domain.SysDept>
     * @author apple
     * @date 2023/4/3 14:44
     */
    List<SysDept> selectByCode(String deptCode);

    /**
     * 新增部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    int insert(SysDept dept);

    /**
     * 修改部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    int update(SysDept dept);

    /**
     * 修改子元素关系
     *
     * @param depts 子元素
     * @return 结果
     */
    int updateDeptChildren(@Param("depts") List<SysDept> depts);

    /**
     * 删除部门管理信息
     *
     * @param id    部门ID
     * @param force 是否强制删除
     * @return 结果
     */
    int deleteById(@Param("id") Long id, @Param("force") boolean force);

    /**
     * 删除部门
     *
     * @param ids   部门id
     * @param force 是否强制删除
     * @return 结果
     */
    int deleteByIds(@Param("ids") Long[] ids, @Param("force") boolean force);
}
