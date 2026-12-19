package com.soar.system.service;

import com.soar.system.domain.SysDiskFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 系统文件 Service接口
 *
 * @author Tengyun Tech
 * @date 2023/05/27 10:31
 */
public interface ISysDiskFileService {

    /**
     * 查询系统文件信息
     *
     * @param id 系统文件ID
     * @return 系统文件信息
     */
    SysDiskFile selectById(Long id);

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
    List<SysDiskFile> selectList(Long folder, String cate, String title, String fileName, String suffix);

    /**
     * 新增系统文件
     *
     * @param sysDiskFile 系统文件信息
     * @return 结果
     */
    boolean insert(SysDiskFile sysDiskFile);

    /**
     * 修改系统文件
     *
     * @param sysDiskFile 系统文件信息
     * @return 结果
     */
    boolean update(SysDiskFile sysDiskFile);

    /**
     * 保存系统文件
     *
     * @param sysDiskFile 系统文件信息
     * @return 结果
     */
    boolean save(SysDiskFile sysDiskFile);

    /**
     * 删除系统文件信息
     *
     * @param id 系统文件ID
     * @return 结果
     */
    boolean deleteById(Long id);

    /**
     * 批量删除系统文件信息
     *
     * @param uids 需要删除的系统文件ID
     * @return 结果
     */
    boolean deleteByIds(Long[] ids);

    /**
     * 保存文件到临时目录
     *
     * @param userId  操作人员
     * @param file 上传的文件
     * @return com.soar.system.domain.SysDiskFile
     * @author apple
     * @date 2023/5/28 22:58
     */
    SysDiskFile saveTmp(Long userId, MultipartFile file) throws IOException;

    /**
     * 删除临时文件
     *
     * @param fileName
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/1/19 17:04
     */
    boolean delTmp(String fileName);

    /**
     * 根据文件名删除文件
     *
     * @param fileName 文件名
     * @return int
     * @author apple
     * @date 2023/7/28 16:57
     */
    int deleteByFileName(String fileName);

    /**
     * 将临时文件转移到正式下
     *
     * @param dir 文件夹
     * @param fid 文件ID
     * @return java.lang.String
     * @author yangzn
     * @date 2023/10/30 13:21
     */
    String keepTmp(String dir, long fid);

    /**
     * 将临时文件转移到正式下
     *
     * @param dir      文件夹
     * @param fid      文件ID
     * @param fileName 新文件名
     * @return java.lang.String
     * @author yangzn
     * @date 2023/10/30 13:21
     */
    String keepTmp(String dir, long fid, String fileName);

    /**
     * 将临时文件转移到正式下
     *
     * @param dir      目录
     * @param fileName 文件名
     * @return java.lang.String
     * @author yangzn
     * @date 2023/10/31 11:45
     */
    String keepTmpByName(String dir, String fileName);

    /**
     * 根据文件名称查询文件信息
     *
    * @param fileName 文件名
     * @return com.soar.system.domain.SysDiskFile
     * @author Tengyun Tech
     * @date 2025/9/3 15:12
     */
    SysDiskFile selectByFileName(String fileName);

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
    String keepTmpByName(String dir, String fileName, String outFileName);

    boolean isTmpFile(String cover);
}
