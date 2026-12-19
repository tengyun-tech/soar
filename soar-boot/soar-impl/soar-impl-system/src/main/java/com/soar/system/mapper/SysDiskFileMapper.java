package com.soar.system.mapper;

import com.soar.system.domain.SysDiskFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统文件 数据层
 * 
 * @author Tengyun Tech
 * @date 2023/05/27 10:31
 */
@Mapper
public interface SysDiskFileMapper {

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
	 * @param folder 所属目录ID
	 * @param cate 文件分组, disk-网络硬盘,tmp-临时
	 * @param title 文件标题
	 * @param fileName 文件名称
	 * @param suffix 文件类型
     * @return 系统文件集合
     */
	List<SysDiskFile> selectList( @Param("folder") Long folder, @Param("cate") String cate, @Param("title") String title, @Param("fileName") String fileName, @Param("suffix") String suffix);
	
	/**
     * 新增系统文件
     * 
     * @param sysDiskFile 系统文件信息
     * @return 结果
     */
	int insert(SysDiskFile sysDiskFile);
	
	/**
     * 修改系统文件
     * 
     * @param sysDiskFile 系统文件信息
     * @return 结果
     */
	int updateById(SysDiskFile sysDiskFile);
	
	/**
     * 删除系统文件
     * 
     * @param id 系统文件ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统文件
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

	/**
	 * 根据文件名删除文件

	 * @param cate 目录
	 * @param fileName 文件名
	 * @return int
	 * @author apple
	 * @date 2023/7/28 16:57
	 */
    int deleteByFileName(@Param("cate")String cate, @Param("fileName")String fileName);

	/**
	 * 根据文件名查询
	 *
	* @param fileName
	 * @return java.util.List<com.soar.system.domain.SysDiskFile>
	 * @author yangzn
	 * @date 2023/10/31 11:46
	 */
    List<SysDiskFile> selectByName(String fileName);
}
