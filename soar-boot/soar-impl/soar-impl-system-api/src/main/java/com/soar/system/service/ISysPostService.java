package com.soar.system.service;

import com.soar.system.domain.SysPost;

import java.util.List;
import java.util.Map;

/**
 * 岗位信息 服务层
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ISysPostService {
    /**
     * 查询岗位信息集合
     *
     * @param post 岗位信息
     * @return 岗位信息集合
     */
    List<SysPost> selectList(SysPost post);

    /**
     * 查询所有岗位
     *
     * @return 岗位列表
     */
    List<SysPost> selectAll();

    /**
     * 根据用户ID查询岗位
     *
     * @param userId 用户UID
     * @return 岗位列表
     */
    Map<String, Object> selectByUserId(Long userId);

    /**
     * 根据用户id 查询岗位信息
     *
     * @param userId 用户Uid
     * @return 用户所有岗位信息
     */
    List<SysPost> selectListByUserId(Long userId);

    /**
     * 通过岗位ID查询岗位信息
     *
     * @param postId 岗位ID
     * @return 角色对象信息
     */
    SysPost selectById(Long postId);

    /**
     * 批量删除岗位信息
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    boolean deleteByIds(String ids);

    /**
     * 新增保存岗位信息
     *
     * @param post 岗位信息
     * @return 结果
     */
    boolean insert(SysPost post);

    /**
     * 修改保存岗位信息
     *
     * @param post 岗位信息
     * @return 结果
     */
    boolean update(SysPost post);

    /**
     * 通过岗位ID查询岗位使用数量
     *
     * @param postId 岗位ID
     * @return 结果
     */
    int countUserPostById(Long postId);

    /**
     * 校验岗位名称
     * @param id
     * @param postName
     * @return
     */
    boolean checkPostNameUnique(Long id, String postName);

    /**
     * 校验岗位编码
     * @param id
     * @param postCode
     * @return
     */
    boolean checkPostCodeUnique(Long id, String postCode);
}
