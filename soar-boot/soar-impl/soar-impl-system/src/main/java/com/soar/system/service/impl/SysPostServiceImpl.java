package com.soar.system.service.impl;

import com.soar.core.exception.business.BusinessException;
import com.soar.system.domain.SysUserPost;
import com.soar.util.Convert;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysPost;
import com.soar.system.mapper.SysPostMapper;
import com.soar.system.mapper.SysUserPostMapper;
import com.soar.system.service.ISysPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 岗位信息 服务层处理
 *
 * @author apple
 * @date 2022/03/23
 */
@Service
@RequiredArgsConstructor
public class SysPostServiceImpl implements ISysPostService {
    private final SysPostMapper postMapper;
    private final SysUserPostMapper userPostMapper;

    /**
     * 查询岗位信息集合
     *
     * @param post 岗位信息
     * @return 岗位信息集合
     */
    @Override
    public List<SysPost> selectList(SysPost post) {
        return postMapper.selectList(post);
    }

    /**
     * 查询所有岗位
     *
     * @return 岗位列表
     */
    @Override
    public List<SysPost> selectAll() {
        return postMapper.selectAll();
    }

    /**
     * 根据用户ID查询岗位
     *
     * @param userId 用户IUD
     * @return 岗位列表
     */
    public Map<String, Object> selectByUserId(Long userId) {
        Map<String, Object> map = new HashMap<>();
        SysPost sysPost = new SysPost();
        sysPost.setStatus("0");
        List<SysPost> posts = postMapper.selectList(sysPost);
        map.put("posts", posts);
        if (userId != null) {
            List<SysUserPost> userPosts = userPostMapper.selectByUserId(userId);
            List<Long> postIds = new ArrayList<>();
            userPosts.forEach(item -> postIds.add(item.getPostId()));
            map.put("postIds", postIds);
        }
        return map;
    }

    /**
     * 根据用户id 查询岗位信息
     *
     * @param userId 用户id
     * @return 用户所有岗位信息
     */
    public List<SysPost> selectListByUserId(Long userId) {
        return postMapper.selectByUserUid(userId);
    }

    /**
     * 通过岗位ID查询岗位信息
     *
     * @param postId 岗位ID
     * @return 角色对象信息
     */
    @Override
    public SysPost selectById(Long postId) {
        return postMapper.selectById(postId);
    }

    /**
     * 批量删除岗位信息
     *
     * @param ids 需要删除的数据ID
     */
    @Override
    public boolean deleteByIds(String ids) {
        Long[] postIds = Convert.toLongArray(ids);
        for (Long postId : postIds) {
            SysPost post = selectById(postId);
            if (countUserPostById(postId) > 0) {
                throw new BusinessException(String.format("%1$s已分配,不能删除", post.getPostName()));
            }
        }
        return postMapper.deleteByIds(postIds) > 0;
    }

    /**
     * 新增保存岗位信息
     *
     * @param post 岗位信息
     * @return 结果
     */
    @Override
    public boolean insert(SysPost post) {
        return postMapper.insert(post) > 0;
    }

    /**
     * 修改保存岗位信息
     *
     * @param post 岗位信息
     * @return 结果
     */
    @Override
    public boolean update(SysPost post) {
        return postMapper.update(post) > 0;
    }

    /**
     * 通过岗位ID查询岗位使用数量
     *
     * @param postId 岗位ID
     * @return 结果
     */
    @Override
    public int countUserPostById(Long postId) {
        return userPostMapper.countByPostId(postId);
    }

    /**
     * 校验岗位名称是否唯一
     *
     * @param id       ID
     * @param postName 名称
     */
    @Override
    public boolean checkPostNameUnique(Long id, String postName) {
        long postId = StringUtils.isNull(id) ? -1L : id;
        List<SysPost> postList = postMapper.checkPostNameUnique(postName);
        if (postList != null) {
            for (SysPost sysPost : postList) {
                if (StringUtils.isNotNull(sysPost) && sysPost.getId() != postId) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * 校验岗位编码是否唯一
     *
     * @param id       ID
     * @param postCode 编码
     */
    @Override
    public boolean checkPostCodeUnique(Long id, String postCode) {
        long postId = StringUtils.isNull(id) ? -1L : id;
        List<SysPost> postList = postMapper.checkPostCodeUnique(postCode);
        if (postList != null) {
            for (SysPost sysPost : postList) {
                if (StringUtils.isNotNull(sysPost) && sysPost.getId() != postId) {
                    return false;
                }
            }
        }
        return true;
    }
}
