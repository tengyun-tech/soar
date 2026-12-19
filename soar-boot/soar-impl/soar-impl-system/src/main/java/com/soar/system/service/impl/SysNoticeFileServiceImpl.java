package com.soar.system.service.impl;

import com.soar.common.constants.FileDir;
import com.soar.util.StringUtils;
import com.soar.core.config.ProjectConfig;
import com.soar.core.utils.file.OssUtils;
import com.soar.system.domain.SysNoticeFile;
import com.soar.system.mapper.SysNoticeFileMapper;
import com.soar.system.service.ISysDiskFileService;
import com.soar.system.service.ISysNoticeFileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 系统消息文件 服务层实现
 *
 * @author apple
 * @date 2023/05/27 16:35
 */
@Service
public class SysNoticeFileServiceImpl implements ISysNoticeFileService {

    private final SysNoticeFileMapper sysNoticeFileMapper;

    private final ISysDiskFileService sysDiskFileService;

    public SysNoticeFileServiceImpl(SysNoticeFileMapper sysNoticeFileMapper, ISysDiskFileService sysDiskFileService) {
        this.sysNoticeFileMapper = sysNoticeFileMapper;
        this.sysDiskFileService = sysDiskFileService;
    }

    /**
     * 查询系统消息文件信息
     *
     * @param id 系统消息文件ID
     * @return 系统消息文件信息
     */
    @Override
    public SysNoticeFile selectById(Long id) {
        return sysNoticeFileMapper.selectById(id);
    }

    /**
     * 查询系统消息文件列表
     *
     * @param notice 通知id
     * @param file   文件id
     * @return 系统消息文件集合
     */
    @Override
    public List<SysNoticeFile> selectList(Long notice, Long file) {
        return sysNoticeFileMapper.selectList(notice, file);
    }

    /**
     * 新增系统消息文件
     *
     * @param sysNoticeFile 系统消息文件信息
     * @return 结果
     */
    @Transactional
    @Override
    public boolean insert(SysNoticeFile sysNoticeFile) {
        //将文件转为正义文件
        String fileName = sysDiskFileService.keepTmpByName(FileDir.NOTICE + "/file", sysNoticeFile.getName());
        sysNoticeFile.setName(fileName);
        return sysNoticeFileMapper.insert(sysNoticeFile) > 0;
    }

    /**
     * 修改系统消息文件
     *
     * @param sysNoticeFile 系统消息文件信息
     * @return 结果
     */
    @Transactional
    @Override
    public boolean update(SysNoticeFile sysNoticeFile) {
        //将文件转为正义文件
        String fileName = sysDiskFileService.keepTmpByName(FileDir.NOTICE + "/file", sysNoticeFile.getName());
        if (!StringUtils.isEmpty(fileName)) {
            //删除原始文件
            SysNoticeFile oldFile = sysNoticeFileMapper.selectById(sysNoticeFile.getId());
            OssUtils.delete(ProjectConfig.getProfile(), oldFile.getName());
        }
        return sysNoticeFileMapper.updateById(sysNoticeFile) > 0;
    }

    /**
     * 保存系统消息文件
     *
     * @param sysNoticeFile 系统消息文件信息
     * @return 结果
     */
    @Override
    public boolean save(SysNoticeFile sysNoticeFile) {
        Long id = sysNoticeFile.getId();
        if (StringUtils.isNotNull(id)) {
            return update(sysNoticeFile);
        }
        return insert(sysNoticeFile);
    }

    /**
     * 删除系统消息文件信息
     *
     * @param id 系统消息文件ID
     * @return 结果
     */
    @Override
    @Transactional
    public boolean deleteById(Long id) {
        SysNoticeFile oldFile = sysNoticeFileMapper.selectById(id);
        boolean flag = sysNoticeFileMapper.deleteById(id) > 0;
        if (flag) {
            //删除文件
            if (!OssUtils.delete(ProjectConfig.getProfile(), oldFile.getName())) {
                throw new RuntimeException("删除文件失败");
            }
        }
        return flag;
    }

    /**
     * 批量删除系统消息文件对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    @Transactional
    public boolean deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) return false;
        for (int i = 0; i < ids.length; i++) {
            deleteById(ids[i]);
        }
        return true;
    }

    /**
     * 删除通知文件
     *
     * @param notice
     * @return boolean
     * @author yangzn
     * @date 2023/11/6 11:39
     */
    @Override
    public boolean deleteByNotice(Long notice) {
        List<SysNoticeFile> files = sysNoticeFileMapper.selectList(notice, null);
        if (files == null || files.size() == 0) return false;
        for (SysNoticeFile file : files) {
            deleteById(file.getId());
        }
        return true;
    }
}
