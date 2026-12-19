package com.soar.system.service;

import com.soar.system.domain.SysArticle;

import java.util.List;
import java.util.Map;

/**
 * 文章发布 Service接口
 * 
 * @author apple
 * @date 2023/07/23 10:42
 */
public interface ISysArticleService {
	
	/**
     * 查询文章发布信息
     * 
     * @param id 文章发布ID
     * @return 文章发布信息
     */
	SysArticle selectById(Long id);
	
	/**
     * 查询文章发布列表
     *
	 * @param pid 上级目录
	 * @param topic 主题编号
	 * @param topicTitle 主题文字
	 * @param type 类型
	 * @param title 标题
     * @return 文章发布集合
     */
	List<SysArticle> selectList(Long pid,String topic,String topicTitle,Integer type,String title);
	
	/**
     * 新增文章发布
     * 
     * @param sysArticle 文章发布信息
     * @return 结果
     */
	boolean insert(SysArticle sysArticle);
	
	/**
     * 修改文章发布
     * 
     * @param sysArticle 文章发布信息
     * @return 结果
     */
	boolean update(SysArticle sysArticle);
	
	/**
     * 保存文章发布
     * 
     * @param sysArticle 文章发布信息
     * @return 结果
     */
	boolean save(SysArticle sysArticle);
	
	/**
     * 删除文章发布信息
     * 
     * @param id 文章发布ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除文章发布信息
     * 
     * @param uids 需要删除的文章发布ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

	/**
	 * 树形列表
	 *
	 * @param type        类型
	 * @param topicTitle 主题
	 * @param title       标题
	 * @return boolean
	 * @author apple
	 * @date 2023/7/23 10:51
	 */
	List<SysArticle> treeList(Integer type, String topicTitle, String title);

	/**
	* 主题列表

	* @return java.util.List<java.util.Map<java.lang.String,java.lang.String>>
	* @author apple
	* @date 2023/7/23 12:59
	*/
	List<Map<String, String>> topicList();
}
