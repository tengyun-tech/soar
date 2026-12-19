package com.soar.system.mapper;

import com.soar.system.domain.SysNews;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统新闻 数据层
 * 
 * @author apple
 * @date 2023/05/27 17:51
 */
@Mapper
public interface SysNewsMapper {

	/**
     * 查询系统新闻信息
     * 
     * @param id 系统新闻ID
     * @return 系统新闻信息
     */
	SysNews selectById(Long id);

	/**
     * 查询系统新闻列表
     *
	 * @param title 标题
	 * @param description 内容简介
	 * @param author 作者
     * @return 系统新闻集合
     */
	List<SysNews> selectList( @Param("title") String title, @Param("description") String description, @Param("author") String author);
	
	/**
     * 新增系统新闻
     * 
     * @param sysNews 系统新闻信息
     * @return 结果
     */
	int insert(SysNews sysNews);
	
	/**
     * 修改系统新闻
     * 
     * @param sysNews 系统新闻信息
     * @return 结果
     */
	int updateById(SysNews sysNews);
	
	/**
     * 删除系统新闻
     * 
     * @param id 系统新闻ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统新闻
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

	/**
	* 获取最新新闻

	* @param num 获取条数
	* @return java.util.List<com.soar.system.domain.SysNews>
	* @author apple
	* @date 2023/5/27 19:41
	*/
    List<SysNews> newest(Integer num);
}
