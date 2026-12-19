package com.soar.system.service.impl;

import com.soar.common.constants.FileDir;
import com.soar.core.config.ProjectConfig;
import com.soar.core.utils.file.OssUtils;
import com.soar.system.domain.SysIdea;
import com.soar.system.domain.SysIdeaReply;
import com.soar.system.mapper.SysIdeaMapper;
import com.soar.system.mapper.SysIdeaReplyMapper;
import com.soar.system.service.ISysIdeaService;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 系统意见建议 服务层实现
 *
 * @author apple
 * @date 2023/07/23 15:27
 */
@Service
public class SysIdeaServiceImpl implements ISysIdeaService {

    private final SysIdeaMapper sysIdeaMapper;
    private final SysIdeaReplyMapper sysIdeaReplyMapper;
    private final SysDiskFileServiceImpl sysDiskFileServiceImpl;

    public SysIdeaServiceImpl(SysIdeaMapper sysIdeaMapper, SysIdeaReplyMapper sysIdeaReplyMapper, SysDiskFileServiceImpl sysDiskFileServiceImpl) {
        this.sysIdeaMapper = sysIdeaMapper;
        this.sysIdeaReplyMapper = sysIdeaReplyMapper;
        this.sysDiskFileServiceImpl = sysDiskFileServiceImpl;
    }

    /**
     * 查询系统意见建议信息
     *
     * @param id 系统意见建议ID
     * @return 系统意见建议信息
     */
    @Override
    public SysIdea selectById(Long id) {
        return sysIdeaMapper.selectById(id);
    }

    /**
     * 查询系统意见建议列表
     *
     * @param type     类型,1-功能建议,2-BUG反馈,3-业务咨询
     * @param content  内容
     * @param contact  联系方式
     * @param status   状态,0-未回复,1-已回复
     * @param createdBy 创建人
     * @return 系统意见建议集合
     */
    @Override
    public List<SysIdea> selectList(String type, String content, String contact, Integer status, Long createdBy) {
        return sysIdeaMapper.selectList(type, content, contact, status, createdBy);
    }

    /**
     * 新增系统意见建议
     *
     * @param sysIdea 系统意见建议信息
     * @return 结果
     */
    @Override
    public boolean insert(SysIdea sysIdea) {
        if (sysIdea.getId() == null) {
            sysIdea.setId(IdUtils.nextId());
        }
        //处理图片
        if (!StringUtils.isEmpty(sysIdea.getImg())) {
            // 保存文件
            // 上传文件路径
            StringBuilder imgs = new StringBuilder();
            String[] arr = sysIdea.getImg().split(";");
            for (String img : arr) {
                String fileName = sysDiskFileServiceImpl.keepTmpByName(FileDir.IDEA + "/img", img);
                imgs.append(fileName).append(";");
            }
            if (!imgs.isEmpty()) {
                imgs = new StringBuilder(imgs.substring(0, imgs.length() - 1));
                sysIdea.setImg(imgs.toString());
            }
        }
        sysIdea.setUpdatedBy(sysIdea.getCreatedBy());
        sysIdea.setUpdatedAt(sysIdea.getCreatedAt());
        return sysIdeaMapper.insert(sysIdea) > 0;
    }

    /**
     * 修改系统意见建议
     *
     * @param sysIdea 系统意见建议信息
     * @return 结果
     */
    @Override
    public boolean update(SysIdea sysIdea) {
        //处理图片
        if (!StringUtils.isEmpty(sysIdea.getImg())) {
            // 先删除原始图片
            SysIdea oldIdea = sysIdea.getId() == null ? null : sysIdeaMapper.selectById(sysIdea.getId());
            if (oldIdea == null) {
                return false;
            }
            // 上传文件路径
            StringBuilder imgs = new StringBuilder();
            String[] arr = sysIdea.getImg().split(";");
            for (String img : arr) {
                String fileName = sysDiskFileServiceImpl.keepTmpByName(FileDir.IDEA + "/img", img);
                if (!StringUtils.isEmpty(fileName)) {
                    imgs.append(fileName).append(";");
                }
            }
            if (!imgs.isEmpty()) {
                imgs = new StringBuilder(imgs.substring(0, imgs.length() - 1));
                sysIdea.setImg(imgs.toString());
            }

            if (!StringUtils.isEmpty(sysIdea.getImg()) && !StringUtils.isEmpty(oldIdea.getImg())) {
                if (!sysIdea.getImg().equals(oldIdea.getImg())) {
                    //有新图片，二期旧图片存在的情况下，需要清除旧图片
                    String[] items = oldIdea.getImg().split(";");
                    for (String item : items) {
                        sysDiskFileServiceImpl.deleteByFileName(item);
                    }
                }
            }
        }
        return sysIdeaMapper.updateById(sysIdea) > 0;
    }

    /**
     * 保存系统意见建议
     *
     * @param sysIdea 系统意见建议信息
     * @return 结果
     */
    @Override
    public boolean save(SysIdea sysIdea) {
        if (sysIdea.getId() != null) {
            return update(sysIdea);
        }
        return insert(sysIdea);
    }

    /**
     * 删除系统意见建议信息
     *
     * @param id 系统意见建议ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        return sysIdeaMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除系统意见建议对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        return sysIdeaMapper.deleteByIds(ids) > 0;
    }

    /**
     * 回复
     *
     * @param ideaId    建议ID
     * @param content   内容
     * @param replyFrom 回复人
     * @param replyTo   回复对象
     * @return com.soar.system.domain.SysIdeaReply
     * @author apple
     * @date 2023/7/23 17:35
     */
    @Override
    @Transactional
    public SysIdeaReply reply(String ideaId, String content, Long replyFrom, Long replyTo) {
        SysIdea oldIdea = sysIdeaMapper.selectById(Long.valueOf(ideaId));
        if (oldIdea == null) {
            return null;
        }
        SysIdea sysIdea = new SysIdea();
        sysIdea.setId(Long.valueOf(ideaId));
        sysIdea.setStatus(1);
        sysIdea.setUpdatedAt(new Date());
        sysIdea.setUpdatedBy(replyFrom);
        sysIdeaMapper.updateById(sysIdea);

        SysIdeaReply re = new SysIdeaReply();
        re.setIdea(oldIdea.getId());
        re.setContent(content);
        re.setReplyTo(replyTo);
        re.setPraise(0);
        re.setCreatedBy(replyFrom);
        re.setCreatedAt(new Date());

        sysIdeaReplyMapper.insert(re);
        return re;
    }
}
