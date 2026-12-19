package com.soar.system.service;

import com.soar.system.domain.SysNews;

import java.io.IOException;
import java.util.List;

/**
 * 系统新闻 Service接口
 * 
 * @author apple
 * @date 2023/05/27 14:36
 */
public interface ISysNewsService {
	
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
	List<SysNews> selectList(String title,String description,String author);
	
	/**
     * 新增系统新闻
     * 
     * @param sysNews 系统新闻信息
     * @return 结果
     */
	boolean insert(SysNews sysNews);
	
	/**
     * 修改系统新闻
     * 
     * @param sysNews 系统新闻信息
     * @return 结果
     */
	boolean update(SysNews sysNews);
	
	/**
     * 保存系统新闻
     * 
     * @param sysNews 系统新闻信息
     * @return 结果
     */
	boolean save(SysNews sysNews) throws IOException;
	
	/**
     * 删除系统新闻信息
     * 
     * @param id 系统新闻ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统新闻信息
     * 
     * @param uids 需要删除的系统新闻ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

	/**
	* 获取最新新闻

	* @param num 获取条数
	* @return java.lang.Object
	* @author apple
	* @date 2023/5/27 19:40
	*/
    List<SysNews> newest(Integer num);

	/**
	* 阅读新闻

	* @param id 新闻ID
	* @return java.lang.Object
	* @author apple
	* @date 2023/6/19 22:46
	*/
	SysNews read(Long id);
}
