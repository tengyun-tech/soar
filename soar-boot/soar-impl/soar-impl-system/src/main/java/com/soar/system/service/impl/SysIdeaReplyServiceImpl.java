package com.soar.system.service.impl;

import com.soar.system.domain.SysIdeaReply;
import com.soar.system.mapper.SysIdeaReplyMapper;
import com.soar.system.service.ISysIdeaReplyService;
import com.soar.util.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统意见建议回复 服务层实现
 *
 * @author apple
 * @date 2023/07/23 16:55
 */
@Service
public class SysIdeaReplyServiceImpl implements ISysIdeaReplyService {

    private final SysIdeaReplyMapper sysIdeaReplyMapper;

    public SysIdeaReplyServiceImpl(SysIdeaReplyMapper sysIdeaReplyMapper) {
        this.sysIdeaReplyMapper = sysIdeaReplyMapper;
    }

    /**
     * 查询系统意见建议回复信息
     *
     * @param id 系统意见建议回复ID
     * @return 系统意见建议回复信息
     */
    @Override
    public SysIdeaReply selectById(Long id) {
        return sysIdeaReplyMapper.selectById(id);
    }

    /**
     * 查询系统意见建议回复列表
     *
     * @param idea    意见ID
     * @param content 回复内容
     * @param replyTo 回复对象
     * @param praise  点赞数量
     * @return 系统意见建议回复集合
     */
    @Override
    public List<SysIdeaReply> selectList(Long idea, String content, String replyTo, Long praise) {
        return sysIdeaReplyMapper.selectList(idea, content, replyTo, praise);
    }

    /**
     * 新增系统意见建议回复
     *
     * @param sysIdeaReply 系统意见建议回复信息
     * @return 结果
     */
    @Override
    public boolean insert(SysIdeaReply sysIdeaReply) {
        sysIdeaReply.setUpdatedBy(sysIdeaReply.getCreatedBy());
        sysIdeaReply.setUpdatedAt(sysIdeaReply.getCreatedAt());
        return sysIdeaReplyMapper.insert(sysIdeaReply) > 0;
    }

    /**
     * 修改系统意见建议回复
     *
     * @param sysIdeaReply 系统意见建议回复信息
     * @return 结果
     */
    @Override
    public boolean update(SysIdeaReply sysIdeaReply) {
        return sysIdeaReplyMapper.updateById(sysIdeaReply) > 0;
    }

    /**
     * 保存系统意见建议回复
     *
     * @param sysIdeaReply 系统意见建议回复信息
     * @return 结果
     */
    @Override
    public boolean save(SysIdeaReply sysIdeaReply) {
        Long id = sysIdeaReply.getId();
        if (StringUtils.isNotNull(id)) {
            return update(sysIdeaReply);
        }
        return insert(sysIdeaReply);
    }

    /**
     * 删除系统意见建议回复信息
     *
     * @param id 系统意见建议回复ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        return sysIdeaReplyMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除系统意见建议回复对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        return sysIdeaReplyMapper.deleteByIds(ids) > 0;
    }

    /**
     * 根据建议查询回复记录
     *
     * @param idea
     * @return java.util.List<com.soar.system.domain.SysIdeaReply>
     * @author apple
     * @date 2023/7/23 17:03
     */
    @Override
    public List<SysIdeaReply> selectByIdea(Long idea) {
        return sysIdeaReplyMapper.selectList(idea, null, null, null);
    }
}
