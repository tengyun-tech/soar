package com.soar.system.service.impl;

import com.soar.util.PathUtil;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.core.config.ProjectConfig;
import com.soar.core.config.ServerConfig;
import com.soar.core.utils.file.FileUtils;
import com.soar.core.utils.file.OssUtils;
import com.soar.system.domain.SysDiskFile;
import com.soar.system.mapper.SysDiskFileMapper;
import com.soar.system.service.ISysDiskFileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 系统文件 服务层实现
 *
 * @author Tengyun Tech
 * @date 2023/05/27 10:31
 */
@Service
public class SysDiskFileServiceImpl implements ISysDiskFileService {
    private final ServerConfig serverConfig;
    private final SysDiskFileMapper sysDiskFileMapper;

    public SysDiskFileServiceImpl(ServerConfig serverConfig, SysDiskFileMapper sysDiskFileMapper) {
        this.serverConfig = serverConfig;
        this.sysDiskFileMapper = sysDiskFileMapper;
    }

    /**
     * 查询系统文件信息
     *
     * @param id 系统文件ID
     * @return 系统文件信息
     */
    @Override
    public SysDiskFile selectById(Long id) {
        return sysDiskFileMapper.selectById(id);
    }

    /**
     * 查询系统文件列表
     *
     * @param folder   所属目录ID
     * @param cate     文件分组, disk-网络硬盘,tmp-临时
     * @param title    文件标题
     * @param fileName 文件名称
     * @param suffix   文件类型
     * @return 系统文件集合
     */
    @Override
    public List<SysDiskFile> selectList(Long folder, String cate, String title, String fileName, String suffix) {
        return sysDiskFileMapper.selectList(folder, cate, title, fileName, suffix);
    }

    /**
     * 新增系统文件
     *
     * @param sysDiskFile 系统文件信息
     * @return 结果
     */
    @Override
    public boolean insert(SysDiskFile sysDiskFile) {
        if (sysDiskFile.getId() == null) {
            sysDiskFile.setId(IdUtils.nextId());
        }
        sysDiskFile.setUpdatedAt(sysDiskFile.getCreatedAt());
        sysDiskFile.setUpdatedBy(sysDiskFile.getUpdatedBy());
        return sysDiskFileMapper.insert(sysDiskFile) > 0;
    }

    /**
     * 修改系统文件
     *
     * @param sysDiskFile 系统文件信息
     * @return 结果
     */
    @Override
    public boolean update(SysDiskFile sysDiskFile) {
        return sysDiskFileMapper.updateById(sysDiskFile) > 0;
    }

    /**
     * 保存系统文件
     *
     * @param sysDiskFile 系统文件信息
     * @return 结果
     */
    @Override
    public boolean save(SysDiskFile sysDiskFile) {
        int rows;
        if (sysDiskFile.getId() != null) {
            rows = sysDiskFileMapper.updateById(sysDiskFile);
        } else {
            rows = sysDiskFileMapper.insert(sysDiskFile);
        }
        return rows > 0;
    }

    /**
     * 删除系统文件信息
     *
     * @param id 系统文件ID
     * @return 结果
     */
    @Transactional
    @Override
    public boolean deleteById(Long id) {
        SysDiskFile df = sysDiskFileMapper.selectById(id);
        if (df == null) {
            return false;
        }
        boolean flag = sysDiskFileMapper.deleteById(id) > 0;
        if (flag) {
            //删除文件系统中的文件
            OssUtils.delete(ProjectConfig.getProfile(), df.getFileName());
        }
        return flag;
    }

    /**
     * 批量删除系统文件对象
     *
     * @param uids 需要删除的数据UID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        for (Long id : ids) {
            deleteById(id);
        }
        return true;
    }

    /**
     * 保存文件到临时目录
     *
     * @param userId  操作人员
     * @param file 上传的文件
     * @return com.soar.system.domain.SysDiskFile
     * @author apple
     * @date 2023/5/28 22:58
     */
    @Override
    public SysDiskFile saveTmp(Long userId, MultipartFile file) throws IOException {
        // 上传文件路径
        String filePath = ProjectConfig.getProfile();
        // 上传并返回新文件名称
        String name = file.getOriginalFilename();
        String fileName = OssUtils.upload(filePath, SysDiskFile.CATE_TMP, file);

        //保存文件相关信息
        SysDiskFile df = new SysDiskFile();
        df.setFolder(0L);
        df.setCate(SysDiskFile.CATE_TMP);
        df.setTitle(name);
        df.setFileName(fileName);
        df.setLength(file.getSize());
        df.setSuffix(FileUtils.getExtension(file));
        df.setUrl(serverConfig.getFilePreviewUrl(fileName));
        df.setCreatedAt(new Date());
        df.setCreatedBy(userId);

        insert(df);
        return df;
    }

    /**
     * 删除临时文件
     *
     * @param fileName
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/1/19 17:07
     */
    @Override
    public boolean delTmp(String fileName) {
        return deleteByFileName(fileName) > 0;
    }

    /**
     * 根据文件名删除文件
     *
     * @param fileName 文件名
     * @return int
     * @author apple
     * @date 2023/7/28 16:57
     */
    @Override
    public int deleteByFileName(String fileName) {
        int size = sysDiskFileMapper.deleteByFileName(null, fileName);
        //删除文件系统中的文件
        OssUtils.delete(ProjectConfig.getProfile(), fileName);
        return size;
    }

    /**
     * 将临时文件转移到正式下
     *
     * @param dir
     * @param fid
     * @return java.lang.String
     * @author yangzn
     * @date 2023/10/30 13:23
     */
    @Override
    public String keepTmp(String dir, long fid) {
        SysDiskFile file = sysDiskFileMapper.selectById(fid);
        if (file == null) {
            return "";
        }
        try {
            //读取文件
            byte[] bytes = FileUtils.readFileToByteArray(new File(ProjectConfig.getProfile(file.getFileName())));
            String suffix = FileUtils.getExtension(file.getFileName());
            String fileName = OssUtils.upload(ProjectConfig.getProfile(), dir, bytes, suffix);
            deleteByIdInternal(fid);
            return fileName;
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 将临时文件转移到正式下
     *
     * @param dir 目录，相对地址
     * @param fid 文件ID
     * @param fileName 新文件名
     * @return java.lang.String
     * @author yangzn
     * @date 2023/10/30 13:23
     */
    @Override
    public String keepTmp(String dir, long fid, String fileName) {
        SysDiskFile file = sysDiskFileMapper.selectById(fid);
        if (file == null) {
            return "";
        }
        fileName = PathUtil.join(dir, fileName);
        try {
            //读取文件
            byte[] bytes = FileUtils.readFileToByteArray(new File(ProjectConfig.getProfile(file.getFileName())));
            OssUtils.upload(ProjectConfig.getProfile(), fileName, bytes);
            deleteByIdInternal(fid);
            return fileName;
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 将临时文件转移到正式下
     *
     * @param dir      目录
     * @param fileName 文件名
     * @return java.lang.String
     * @author yangzn
     * @date 2023/10/31 11:45
     */
    @Override
    public String keepTmpByName(String dir, String fileName) {
        List<SysDiskFile> files = sysDiskFileMapper.selectByName(fileName);
        if (files != null && !files.isEmpty()) {
            return keepTmp(dir, files.get(0).getId());
        }
        return null;
    }

    @Override
    public SysDiskFile selectByFileName(String fileName) {
        List<SysDiskFile> files = sysDiskFileMapper.selectByName(fileName);
        if (files != null && !files.isEmpty()) {
            return files.get(0);
        }
        return null;
    }

    /**
     * 将临时文件转移到正式下
     *
     * @param dir         目录
     * @param fileName    文件名
     * @param outFileName 新文件名
     * @return java.lang.String
     * @author yangzn
     * @date 2023/10/31 11:45
     */
    @Override
    public String keepTmpByName(String dir, String fileName, String outFileName) {
        List<SysDiskFile> files = sysDiskFileMapper.selectByName(fileName);
        if (files != null && !files.isEmpty()) {
            return keepTmp(dir, files.get(0).getId(), outFileName);
        }
        return null;
    }

    /**
     * 判断文件是不是临时文件
     *
     * @return boolean true-是，false-不是
     * @author Tengyun Tech
     * @date 2025/5/29 17:02
     */
    @Override
    public boolean isTmpFile(String cover) {
        return cover != null && cover.startsWith(SysDiskFile.CATE_TMP);
    }

    private boolean deleteByIdInternal(Long id) {
        SysDiskFile df = sysDiskFileMapper.selectById(id);
        boolean flag = df != null && sysDiskFileMapper.deleteById(df.getId()) > 0;
        if (flag) {
            OssUtils.delete(ProjectConfig.getProfile(), df.getFileName());
        }
        return flag;
    }
}
