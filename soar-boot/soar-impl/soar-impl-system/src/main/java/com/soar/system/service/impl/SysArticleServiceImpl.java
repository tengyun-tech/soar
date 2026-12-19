package com.soar.system.service.impl;

import com.soar.common.constants.FileDir;
import com.soar.core.config.ProjectConfig;
import com.soar.core.utils.file.OssUtils;
import com.soar.system.domain.SysArticle;
import com.soar.system.mapper.SysArticleMapper;
import com.soar.system.service.ISysArticleService;
import com.soar.util.Convert;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文章发布 服务层实现
 *
 * @author apple
 * @date 2023/07/23 10:42
 */
@Service
@Slf4j
public class SysArticleServiceImpl implements ISysArticleService {

    private final SysArticleMapper sysArticleMapper;

    public SysArticleServiceImpl(SysArticleMapper sysArticleMapper) {
        this.sysArticleMapper = sysArticleMapper;
    }

    /**
     * 查询文章发布信息
     *
     * @param id 文章发布ID
     * @return 文章发布信息
     */
    @Override
    public SysArticle selectById(Long id) {
        SysArticle sysArticle = sysArticleMapper.selectById(id);
        if (sysArticle == null) {
            return null;
        }
        if (sysArticle.getContent() != null && sysArticle.getContent().endsWith(".html")) {
            sysArticle.setContent(OssUtils.readContent(sysArticle.getContent()));
        }
        return sysArticle;
    }

    /**
     * 查询文章发布列表
     *
     * @param pid        上级目录
     * @param topic      主题编号
     * @param topicTitle 主题文字
     * @param type       类型
     * @param title      标题
     * @return 文章发布集合
     */
    @Override
    public List<SysArticle> selectList(Long pid, String topic, String topicTitle, Integer type, String title) {
        return sysArticleMapper.selectList(pid, topic, topicTitle, type, title);
    }

    /**
     * 新增文章发布
     *
     * @param sysArticle 文章发布信息
     * @return 结果
     */
    @Override
    public boolean insert(SysArticle sysArticle) {
        if (sysArticle.getId() == null) {
            sysArticle.setId(IdUtils.nextId());
        }
        if (StringUtils.isEmpty(sysArticle.getTopic())) {
            String newTopic = "";
            if (!StringUtils.isEmpty(sysArticle.getTopicTitle())) {
                List<SysArticle> _t = sysArticleMapper.selectList(null, null, sysArticle.getTopicTitle(), null, null);
                if (_t != null && _t.size() > 0) {
                    newTopic = _t.get(0).getTopic();
                }
            }
            if (StringUtils.isEmpty(newTopic)) {
                if (sysArticle.getPid() != null && sysArticle.getPid() != 0) {
                    //使用上级的topic
                    SysArticle _p = sysArticleMapper.selectById(sysArticle.getPid());
                    newTopic = _p.getTopic();
                    sysArticle.setTopicTitle(_p.getTopicTitle());
                } else {
                    //获取主题编号
                    String maxTopic = sysArticleMapper.getMaxTopic();

                    if (StringUtils.isNumeric((maxTopic))) {
                        int t = Convert.toInt(maxTopic, 0);
                        if (t == 0) {
                            newTopic = StringUtils.randomStr(16);
                        } else {
                            newTopic = String.valueOf(t + 1);
                        }
                    } else {
                        newTopic = StringUtils.randomStr(16);
                    }
                    //校验topic是否存在
                    List<SysArticle> list = sysArticleMapper.selectList(null, newTopic, null, null, null);
                    while (list != null && list.size() > 0) {
                        newTopic = StringUtils.randomStr(16);
                        list = sysArticleMapper.selectList(null, newTopic, null, null, null);
                    }
                }
            }
            sysArticle.setTopic(newTopic);
        }
        sysArticle.setUpdatedBy(sysArticle.getCreatedBy());
        sysArticle.setUpdatedAt(sysArticle.getCreatedAt());
        sysArticle.fix();
        //保存文件
        try {
            String fileName = OssUtils.upload(ProjectConfig.getProfile(), FileDir.ARTICLE + "/" + sysArticle.getTopicTitle(), sysArticle.getContent(), ".html");
            sysArticle.setContent(fileName);
        } catch (Exception e) {
            log.warn("新增文章时保存内容文件失败: id={}", sysArticle.getId(), e);
            return false;
        }
        return sysArticleMapper.insert(sysArticle) > 0;
    }

    /**
     * 修改文章发布
     *
     * @param sysArticle 文章发布信息
     * @return 结果
     */
    @Override
    public boolean update(SysArticle sysArticle) {
        sysArticle.fix();
        //保存文件
        try {
            // TODO: 2023/10/29 删除原始文件
            String fileName = OssUtils.upload(ProjectConfig.getProfile(), FileDir.ARTICLE + "/" + sysArticle.getTopicTitle(), sysArticle.getContent(), ".html");
            sysArticle.setContent(fileName);
        } catch (Exception e) {
            log.warn("更新文章时保存内容文件失败: id={}", sysArticle.getId(), e);
            return false;
        }
        return sysArticleMapper.updateById(sysArticle) > 0;
    }

    /**
     * 保存文章发布
     *
     * @param sysArticle 文章发布信息
     * @return 结果
     */
    @Override
    public boolean save(SysArticle sysArticle) {
        if (sysArticle.getId() != null) {
            return update(sysArticle);
        }
        return insert(sysArticle);
    }

    /**
     * 删除文章发布信息
     *
     * @param id 文章发布ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        // TODO: 2023/10/29 删除原始文件
        return sysArticleMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除文章发布对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        // TODO: 2023/10/29 删除原始文件
        return sysArticleMapper.deleteByIds(ids) > 0;
    }

    /**
     * 树形列表
     *
     * @param type       类型
     * @param topicTitle 主题
     * @param title      标题
     * @return 文章发布集合树形结构
     * @author apple
     * @date 2023/7/23 10:51
     */
    @Override
    public List<SysArticle> treeList(Integer type, String topicTitle, String title) {
        List<SysArticle> list = selectList(null, null, topicTitle, type, title);
        return toTree(list);
    }


    private List<SysArticle> toTree(List<SysArticle> list) {
        List<SysArticle> out = new ArrayList<>();
        Map<String, SysArticle> map = new HashMap<>();
        for (SysArticle article : list) {
            map.put(article.getId().toString(), article);
        }
        for (SysArticle article : list) {
            if (article.getPid() == null) {
                out.add(article);
                continue;
            }
            String key = article.getPid().toString();
            if (!map.containsKey(key)) {
                //第一级
                out.add(article);
                continue;
            }
            map.get(key).addChild(article);
        }
        return out;
    }

    /**
     * 主题列表
     *
     * @return java.util.List<java.util.Map < java.lang.String, java.lang.String>>
     * @author apple
     * @date 2023/7/23 13:00
     */
    @Override
    public List<Map<String, String>> topicList() {
        return sysArticleMapper.topicList();
    }
}
