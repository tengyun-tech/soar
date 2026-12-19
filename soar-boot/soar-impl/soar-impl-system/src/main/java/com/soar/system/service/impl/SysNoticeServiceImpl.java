package com.soar.system.service.impl;

import com.soar.common.constants.FileDir;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.core.config.ProjectConfig;
import com.soar.core.utils.file.OssUtils;
import com.soar.system.domain.*;
import com.soar.system.domain.SysNotice;
import com.soar.system.domain.SysNoticeFile;
import com.soar.system.domain.SysNoticeRead;
import com.soar.system.domain.SysNoticeRecv;
import com.soar.system.mapper.SysNoticeMapper;
import com.soar.system.service.*;
import com.soar.system.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 通知公告 服务层实现
 *
 * @author apple
 * @date 2023/05/27 16:35
 */
@Service
@Slf4j
public class SysNoticeServiceImpl implements ISysNoticeService {

    private final SysNoticeMapper sysNoticeMapper;

    private final ISysNoticeReadService sysNoticeReadService;

    private final ISysNoticeRecvService sysNoticeRecvService;

    private final ISysNoticeFileService sysNoticeFileService;

    private final ISysDiskFileService sysDiskFileService;

    public SysNoticeServiceImpl(SysNoticeMapper sysNoticeMapper, ISysNoticeReadService sysNoticeReadService, ISysNoticeRecvService sysNoticeRecvService, ISysNoticeFileService sysNoticeFileService, ISysDiskFileService sysDiskFileService) {
        this.sysNoticeMapper = sysNoticeMapper;
        this.sysNoticeReadService = sysNoticeReadService;
        this.sysNoticeRecvService = sysNoticeRecvService;
        this.sysNoticeFileService = sysNoticeFileService;
        this.sysDiskFileService = sysDiskFileService;
    }

    /**
     * 查询通知公告信息
     *
     * @param id 通知公告ID
     * @return 通知公告信息
     */
    @Override
    public SysNotice selectById(Long id) {
        SysNotice notice = sysNoticeMapper.selectById(id);
        if (notice == null) {
            return null;
        }
        //查找文件
        if (notice.getFileCnt() != null && notice.getFileCnt() > 0) {
            List<SysNoticeFile> files = sysNoticeFileService.selectList(notice.getId(), null);
            notice.setFileList(files);
        }
        //查找接收人
        if (SysNotice.TYPE_3 == notice.getType()) {
            notice.setRecvs(sysNoticeRecvService.selectList(notice.getId(), null));
        }
        if (!StringUtils.isEmpty(notice.getContent()) && notice.getContent().endsWith(".html")) {
            notice.setContent(OssUtils.readContent(notice.getContent()));
        }
        return notice;
    }

    /**
     * 查询通知公告列表
     *
     * @param types       类型
     * @param title       标题
     * @param description 简介
     * @return 通知公告集合
     */
    @Override
    public List<SysNotice> selectList(String types, String title, String description) {
        return sysNoticeMapper.selectList(types, title, description);
    }

    /**
     * 新增通知公告
     *
     * @param sysNotice 通知公告信息
     * @return 结果
     */
    @Override
    @Transactional
    public boolean insert(SysNotice sysNotice) {
        if (sysNotice.getId() == null) {
            sysNotice.setId(IdUtils.nextId());
        }
        sysNotice.setUpdatedBy(sysNotice.getCreatedBy());
        sysNotice.setUpdatedAt(sysNotice.getCreatedAt());
        sysNotice.setFileCnt(calcFileCnt(sysNotice));
        sysNotice.fix();
        try {
            //处理封面图片
            if (!sysDiskFileService.isTmpFile(sysNotice.getCover())) {
                //将临时图片移入正式图片库
                String fileName = sysDiskFileService.keepTmpByName(FileDir.NOTICE + "/cover", sysNotice.getCover());
                sysNotice.setCover(fileName);
            }
            String fileName = OssUtils.upload(ProjectConfig.getProfile(), FileDir.ARTICLE, sysNotice.getContent(), ".html");
            sysNotice.setContent(fileName);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        boolean flag = sysNoticeMapper.insert(sysNotice) > 0;
        if (flag) {
            saveNoticeFile(sysNotice);
            saveRecv(sysNotice, false);
        }
        return flag;
    }

    /**
     * 修改通知公告
     *
     * @param sysNotice 通知公告信息
     * @return 结果
     */
    @Transactional
    @Override
    public boolean update(SysNotice sysNotice) {
        SysNotice oldNotice = sysNotice.getId() == null ? null : sysNoticeMapper.selectById(sysNotice.getId());
        if (oldNotice == null) {
            return false;
        }
        // 关联表仍然依赖 notice.id，先回填主键
        sysNotice.setId(oldNotice.getId());
        saveNoticeFile(sysNotice);
        saveRecv(sysNotice, true);
        sysNotice.fix();
        try {
            //处理封面图片
            if (sysDiskFileService.isTmpFile(sysNotice.getCover())) {
                //删除原始图片
                if (!StringUtils.isEmpty(oldNotice.getCover())) {
                    if (!oldNotice.getCover().equals(sysNotice.getCover())) {
                        OssUtils.delete(ProjectConfig.getProfile(), oldNotice.getCover());
                    }
                }
                //将临时图片移入正式图片库
                String fileName = sysDiskFileService.keepTmpByName(FileDir.NOTICE + "/cover", sysNotice.getCover());
                sysNotice.setCover(fileName);
            }
            // 删除原始文件
            if (sysNotice.getContent().endsWith(".html")) {
                OssUtils.delete(ProjectConfig.getProfile(), sysNotice.getContent());
            }
            String fileName = OssUtils.upload(ProjectConfig.getProfile(), FileDir.ARTICLE, sysNotice.getContent(), ".html");
            sysNotice.setContent(fileName);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return sysNoticeMapper.updateById(sysNotice) > 0;
    }

    /**
     * 计算有效文件的数量
     *
     * @param sysNotice 通知公告
     * @return java.lang.Long
     * @author apple
     * @date 2023/5/28 23:21
     */
    private Long calcFileCnt(SysNotice sysNotice) {
        if (sysNotice.getFileList() != null) {
            return (long) sysNotice.getFileList().size();
        }
        return 0L;
    }

    /**
     * 保存接收人
     *
     * @param sysNotice 通知公告
     * @author apple
     * @date 2023/5/28 23:19
     */
    private void saveRecv(SysNotice sysNotice, boolean isEdit) {
        //插入接收人
        if (SysNotice.TYPE_3 == sysNotice.getType() && sysNotice.getRecvs() != null && !sysNotice.getRecvs().isEmpty()) {
            if (isEdit) {
                sysNoticeRecvService.deleteByNotice(sysNotice.getId());
            }
            for (SysNoticeRecv recv : sysNotice.getRecvs()) {
                recv.setNotice(sysNotice.getId());
                sysNoticeRecvService.insert(recv);
            }
        }
    }

    /**
     * 保存文件
     *
     * @param sysNotice 通知公告
     * @author apple
     * @date 2023/5/28 23:19
     */
    private void saveNoticeFile(SysNotice sysNotice) {
        //处理文件
        if (sysNotice.getFileList() != null && !sysNotice.getFileList().isEmpty()) {
            int cnt = 0;
            for (SysNoticeFile item : sysNotice.getFileList()) {
                item.setNotice(sysNotice.getId());
                if (item.getDelFlag() == 1) {
                    sysNoticeFileService.deleteById(item.getId());
                } else if (item.getId() == null) {
                    sysNoticeFileService.insert(item);
                    cnt++;
                }else{
                    //没有变的文件
                    cnt++;
                }
            }
            sysNotice.setFileCnt((long) cnt);
        }
    }

    /**
     * 保存通知公告
     *
     * @param sysNotice 通知公告信息
     * @return 结果
     */
    @Override
    @Transactional
    public boolean save(SysNotice sysNotice) throws IOException {
        if (sysNotice.getId() != null) {
            return update(sysNotice);
        }
        return insert(sysNotice);
    }

    /**
     * 删除通知公告信息
     *
     * @param id 通知公告ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        // TODO: 2023/10/29 删除原始文件
        return sysNoticeMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除通知公告对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        // TODO: 2023/10/29 删除原始文件
        return sysNoticeMapper.deleteByIds(ids) > 0;
    }

    /**
     * 批量删除通知公告信息
     *
     * @param userId      用户ID
     * @param types       类型
     * @param title       标题
     * @param description 简介
     * @return java.util.List<com.soar.system.domain.SysNotice>
     * @author apple
     * @date 2023/5/27 17:06
     */
    @Override
    public List<SysNotice> selectListByUser(Long userId, String types, String title, String description) {
        return sysNoticeMapper.selectListByUser(userId, types, title, description);
    }

    /**
     * 阅读通知公告
     *
     * @param userId    用户唯一编号
     * @param notice 通知公告ID
     * @return com.soar.system.domain.SysNotice
     * @author apple
     * @date 2023/5/27 17:24
     */
    @Override
    @Transactional
    public SysNotice readNotice(Long userId, String noticeId) {
        SysNotice sysNotice = selectById(Long.valueOf(noticeId));
        if (sysNotice == null) {
            return null;
        }
        SysNoticeRead read = new SysNoticeRead();
        read.setUserId(userId);
        read.setNotice(sysNotice.getId());
        read.setReadSeconds(0L);
        read.setCreatedAt(new Date());
        List<SysNoticeRead> notices = sysNoticeReadService.selectList(userId, sysNotice.getId());
        if (notices != null && !notices.isEmpty()) {
            read.setId(notices.get(0).getId());
            sysNoticeReadService.update(read);
        } else {
            sysNoticeReadService.insert(read);
        }
        sysNotice.setReadId(read.getId());

        //更新阅读量
        sysNotice.readInc();
        SysNotice _notice = new SysNotice();
        _notice.setId(sysNotice.getId());
        _notice.setReadCnt(sysNotice.getReadCnt());
        sysNoticeMapper.updateById(_notice);
        return sysNotice;
    }

    @Override
    public List<Map<String, Integer>> unreadForUser(Long userId, String types) {
        return sysNoticeMapper.unreadForUser(userId, types);
    }
}
