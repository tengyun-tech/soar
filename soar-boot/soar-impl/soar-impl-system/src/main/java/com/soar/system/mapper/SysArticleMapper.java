package com.soar.system.mapper;

import com.soar.system.domain.SysArticle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 文章发布 数据层
 *
 * @author apple
 * @date 2023/07/23 10:42
 */
@Mapper
public interface SysArticleMapper {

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
     * @param topic      主题编号
     * @param pid        上级目录
     * @param topicTitle 主题文字
     * @param type       类型
     * @param title      标题
     * @return 文章发布集合
     */
    List<SysArticle> selectList(@Param("pid") Long pid, @Param("topic") String topic, @Param("topicTitle") String topicTitle, @Param("type") Integer type, @Param("title") String title);

    /**
     * 新增文章发布
     *
     * @param sysArticle 文章发布信息
     * @return 结果
     */
    int insert(SysArticle sysArticle);

    /**
     * 修改文章发布
     *
     * @param sysArticle 文章发布信息
     * @return 结果
     */
    int updateById(SysArticle sysArticle);

    /**
     * 删除文章发布
     *
     * @param id 文章发布ID
     * @return 结果
     */
    int deleteById(Long id);

    /**
     * 批量删除文章发布
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

    /**
     * 获取最大的主题编号
     *
     * @return java.lang.String
     * @author apple
     * @date 2023/7/23 11:31
     */
    String getMaxTopic();

    /**
     * 主题列表
     *
     * @return java.util.List<java.util.Map < java.lang.String, java.lang.String>>
     * @author apple
     * @date 2023/7/23 13:00
     */
    List<Map<String, String>> topicList();
}
