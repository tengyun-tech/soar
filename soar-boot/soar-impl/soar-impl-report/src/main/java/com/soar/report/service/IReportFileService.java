package com.soar.report.service;

import com.soar.report.domain.ReportFile;

import java.util.List;

/**
 * 报表 Service接口
 *
 * @author teyu
 * @date 2022-07-22
 */
public interface IReportFileService {

    /**
     * 查询报表信息
     *
     * @param id 报表ID
     * @return 报表信息
     */
    ReportFile selectById(Long id);

    /**
     * 查询报表信息
     *
     * @param name 报表名称
     * @return
     */
    ReportFile selectByName(String name);

    /**
     * 查询报表列表
     *
     * @param reportFile 报表信息
     * @return 报表集合
     */
    List<ReportFile> selectList(ReportFile reportFile);

    /**
     * 新增报表
     *
     * @param reportFile 报表信息
     * @return 结果
     */
    boolean insert(ReportFile reportFile) throws Exception;

    /**
     * 只插入报表记录，不插入报表内容
     *
     * @param reportFile 报表信息
     * @return boolean
     * @author Tengyun Tech
     * @date 2025/4/2 10:19
     */
    boolean insertNoContent(ReportFile reportFile) throws Exception;

    /**
     * 修改报表
     *
     * @param reportFile 报表信息
     * @return 结果
     */
    boolean update(ReportFile reportFile) throws Exception;

    /**
     * 保存报表
     *
     * @param reportFile 报表信息
     * @return 结果
     */
    boolean save(ReportFile reportFile) throws Exception;

    /**
     * 删除报表信息
     *
     * @param id 报表ID
     * @return 结果
     */
    boolean deleteById(Long id);

    /**
     * 删除报表信息
     *
     * @param name 报表名称
     * @return
     */
    boolean deleteByName(String name);

    /**
     * 批量删除报表信息
     *
     * @param ids 需要删除的报表ID
     * @return 结果
     */
    boolean batchDelete(Long[] ids);

    /**
     * 根据代码查询
     *
     * @param code
     * @return com.soar.report.domain.ReportFile
     * @author Tengyun Tech
     * @date 2024/1/18 23:31
     */
    ReportFile selectByCode(String code);
}
