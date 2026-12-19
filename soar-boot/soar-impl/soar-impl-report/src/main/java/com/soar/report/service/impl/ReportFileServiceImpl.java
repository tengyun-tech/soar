package com.soar.report.service.impl;

import com.bstek.ureport.provider.report.file.FileReportProvider;
import com.soar.auth.utils.SecurityUtil;
import com.soar.core.utils.file.OssUtils;
import com.soar.report.domain.ReportFile;
import com.soar.report.mapper.ReportFileMapper;
import com.soar.report.service.IReportFileService;
import com.soar.report.ureport.provider.MySQLReportProvider;
import com.soar.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

/**
 * 报表 服务层实现
 *
 * @author teyu
 * @date 2022-07-22
 */
@Service
@Slf4j
public class ReportFileServiceImpl implements IReportFileService {

    private final ReportFileMapper reportFileMapper;
    private final FileReportProvider fileReportProvider;
    private final MySQLReportProvider mysqlReportProvider;

    public ReportFileServiceImpl(ReportFileMapper reportFileMapper, FileReportProvider fileReportProvider, MySQLReportProvider mysqlReportProvider) {
        this.reportFileMapper = reportFileMapper;
        this.fileReportProvider = fileReportProvider;
        this.mysqlReportProvider = mysqlReportProvider;
    }

    /**
     * 查询报表信息
     *
     * @param id 报表ID
     * @return 报表信息
     */
    @Override
    public ReportFile selectById(Long id) {
        return reportFileMapper.selectById(id);
    }

    @Override
    public ReportFile selectByName(String name) {
        return reportFileMapper.selectByName(name);
    }

    /**
     * 查询报表列表
     *
     * @param reportFile 报表
     * @return 报表集合
     */
    @Override
    public List<ReportFile> selectList(ReportFile reportFile) {
        return reportFileMapper.selectList(reportFile);
    }

    /**
     * 新增报表
     *
     * @param reportFile 报表信息
     * @return 结果
     */
    @Override
    public boolean insert(ReportFile reportFile) throws Exception {
        if (insertNoContent(reportFile)) {
            //保存报表内容
            if (reportFile.getName().startsWith(mysqlReportProvider.getPrefix())) {
                mysqlReportProvider.saveReport(reportFile.getName(), new String(reportFile.getContent()));
            } else if (reportFile.getName().startsWith(fileReportProvider.getPrefix())) {
                fileReportProvider.saveReport(reportFile.getName(), new String(reportFile.getContent()));
            } else {
                throw new RuntimeException("没有报表存储服务");
            }
            return true;
        }
        return false;
    }

    /**
     * 只插入报表记录，不插入报表内容
     *
     * @param reportFile 报表信息
     * @return boolean
     * @author Tengyun Tech
     * @date 2025/4/2 10:19
     */
    @Override
    public boolean insertNoContent(ReportFile reportFile) throws Exception {
        if (reportFile.getCreatedAt() == null) reportFile.setCreatedAt(new Date());
        try {
            if (reportFile.getCreatedBy() == null) reportFile.setCreatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }

        String allowSuffix = "";
        if ("1".equals(reportFile.getType())) {
            //UReport报表，名字格式需要重构
            String name = fixUReportFileName(reportFile.getName());
            reportFile.setName(name);
            allowSuffix = ".xml";

            //默认报表
            if (reportFile.getReportFile() == null) {
                //如果没有内容，需要设置初始化内容
                Resource temp = new ClassPathResource("ureport.xml");
                if (temp.exists()) {
                    try {
                        ByteArrayOutputStream bis = new ByteArrayOutputStream();
                        InputStream is = temp.getInputStream();
                        int len;
                        byte[] buffer = new byte[1024];
                        while ((len = is.read(buffer)) > 0) {
                            bis.write(buffer, 0, len);
                        }
                        is.close();
                        reportFile.setContent(bis.toByteArray());
                    } catch (Exception e) {
                        log.error("读取ureport模版失败", e);
                    }
                }
            }
        } else if ("2".equals(reportFile.getType())) {
            allowSuffix = ".jasper,.jrxml";
        }
        //如果有上传文件，则存入
        if (reportFile.getReportFile() != null) {
            if (!assertFileAllowed(reportFile.getReportFile().getName(), allowSuffix)) {
                //格式不正确
                throw new Exception("非法的格式，只支持" + allowSuffix + "文件");
            }
            byte[] bytes = OssUtils.readBytes(reportFile.getReportFile().getName());
            reportFile.setContent(bytes);
            //删除临时文件
            OssUtils.delete("tmp", reportFile.getReportFile().getName());
        }

        reportFile.setUpdatedAt(reportFile.getCreatedAt());
        reportFile.setUpdatedBy(reportFile.getCreatedBy());

        byte[] content = reportFile.getContent();
        if ("1".equals(reportFile.getType())) {
            reportFile.setContent(null);
        }
        try {
            boolean flag = reportFileMapper.insert(reportFile) > 0;
            reportFile.setContent(content);
            return flag;
        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("报表已存在");
            }
            return false;
        }
    }

    /**
     * 修改报表
     *
     * @param reportFile 报表信息
     * @return 结果
     */
    @Override
    public boolean update(ReportFile reportFile) throws Exception {
        reportFile.setUpdatedAt(new Date());
        String allowSuffix = "";
        if ("1".equals(reportFile.getType())) {
            //UReport报表，名字格式需要重构
            String name = fixUReportFileName(reportFile.getName());
            reportFile.setName(name);
            allowSuffix = ".xml";
        } else if ("2".equals(reportFile.getType())) {
            allowSuffix = ".jasper,.jrxml";
        }
        //如果有上传文件，则存入
        if (reportFile.getReportFile() != null) {
            if (!assertFileAllowed(reportFile.getReportFile().getName(), allowSuffix)) {
                //格式不正确
                throw new Exception("非法的格式，只支持" + allowSuffix + "文件");
            }
            byte[] bytes = OssUtils.readBytes(reportFile.getReportFile().getName());
            reportFile.setContent(bytes);
            //删除临时文件
            OssUtils.delete("tmp", reportFile.getReportFile().getName());
        }
        try {
            reportFile.setUpdatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        if ("1".equals(reportFile.getType())) {
            //保存报表内容
            if (reportFile.getContent() != null) {
                if (reportFile.getName().startsWith(mysqlReportProvider.getPrefix())) {
                    mysqlReportProvider.saveReport(reportFile.getName(), new String(reportFile.getContent()));
                } else if (reportFile.getName().startsWith(fileReportProvider.getPrefix())) {
                    fileReportProvider.saveReport(reportFile.getName(), new String(reportFile.getContent()));
                } else {
                    throw new RuntimeException("没有报表存储服务");
                }
            }
            reportFile.setContent(null);
        }
        return reportFileMapper.updateById(reportFile) > 0;
    }

    /**
     * 保存报表
     *
     * @param reportFile 报表信息
     * @return 结果
     */
    @Override
    public boolean save(ReportFile reportFile) throws Exception {
        Long id = reportFile.getId();
        if (StringUtils.isNotNull(id)) {
            return update(reportFile);
        }
        return insert(reportFile);
    }

    /**
     * 删除报表信息
     *
     * @param id 报表ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        //删除报表文件
        ReportFile reportFile = reportFileMapper.selectById(id);
        if (reportFile == null) return false;
        if (reportFile.getName().startsWith(fileReportProvider.getPrefix())) {
            fileReportProvider.deleteReport(reportFile.getName());
        } else if (reportFile.getName().startsWith(mysqlReportProvider.getPrefix())) {
            mysqlReportProvider.deleteReport(reportFile.getName());
        }
        return reportFileMapper.deleteById(id) > 0;
    }

    @Override
    public boolean deleteByName(String name) {
        ReportFile reportFile = reportFileMapper.selectByName(name);
        if (reportFile == null) return false;
        if (reportFile.getName().startsWith(fileReportProvider.getPrefix())) {
            fileReportProvider.deleteReport(reportFile.getName());
        } else if (reportFile.getName().startsWith(mysqlReportProvider.getPrefix())) {
            mysqlReportProvider.deleteReport(reportFile.getName());
        }
        return reportFileMapper.deleteByName(name) > 0;
    }

    /**
     * 批量删除报表对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean batchDelete(Long[] ids) {
        for (Long id : ids) {
            deleteById(id);
        }
        return true;
    }

    /**
     * 根据代码查询
     *
     * @param code 代码
     * @return com.soar.report.domain.ReportFile
     * @author Tengyun Tech
     * @date 2024/1/18 23:33
     */
    @Override
    public ReportFile selectByCode(String code) {
        return reportFileMapper.selectByCode(code);
    }

    private String fixUReportFileName(String name) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(name)) {
            return name;
        }
        if (name.startsWith(fileReportProvider.getPrefix()) || name.startsWith(mysqlReportProvider.getPrefix())) {
            return name;
        }
        if (!mysqlReportProvider.disabled()) {
            name = mysqlReportProvider.getPrefix() + name;
        } else if (!fileReportProvider.disabled()) {
            name = fileReportProvider.getPrefix() + name;
        } else {
            throw new RuntimeException("没有报表存储服务");
        }
        if (!name.endsWith(".ureport.xml")) {
            name += ".ureport.xml";
        }
        return name;
    }

    private boolean assertFileAllowed(String fileName, String suffix) {
        String[] arr = suffix.split(",");
        for (String s : arr) {
            if (fileName.endsWith(s)) {
                return true;
            }
        }
        return false;
    }
}
