package com.soar.system.service.impl;

import com.soar.common.constants.FileDir;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.core.config.ProjectConfig;
import com.soar.core.utils.file.OssUtils;
import com.soar.system.domain.SysNews;
import com.soar.system.mapper.SysNewsMapper;
import com.soar.system.service.ISysDiskFileService;
import com.soar.system.service.ISysNewsService;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

/**
 * 系统新闻 服务层实现
 *
 * @author apple
 * @date 2023/05/27 17:51
 */
@Service
@Slf4j
public class SysNewsServiceImpl implements ISysNewsService {

    private final SysNewsMapper sysNewsMapper;

    private final ISysDiskFileService sysDiskFileService;

    public SysNewsServiceImpl(SysNewsMapper sysNewsMapper, ISysDiskFileService sysDiskFileService) {
        this.sysNewsMapper = sysNewsMapper;
        this.sysDiskFileService = sysDiskFileService;
    }

    /**
     * 查询系统新闻信息
     *
     * @param id 系统新闻ID
     * @return 系统新闻信息
     */
    @Override
    public SysNews selectById(Long id) {
        SysNews news = sysNewsMapper.selectById(id);
        if (news == null) {
            return null;
        }
        if (!StringUtils.isEmpty(news.getContent()) && news.getContent().endsWith(".html")) {
            news.setContent(OssUtils.readContent(news.getContent()));
        }
        return news;
    }

    /**
     * 查询系统新闻列表
     *
     * @param title       标题
     * @param description 内容简介
     * @param author      作者
     * @return 系统新闻集合
     */
    @Override
    public List<SysNews> selectList(String title, String description, String author) {
        return sysNewsMapper.selectList(title, description, author);
    }

    /**
     * 新增系统新闻
     *
     * @param sysNews 系统新闻信息
     * @return 结果
     */
    @Override
    public boolean insert(SysNews sysNews) {
        if (sysNews.getId() == null) {
            sysNews.setId(IdUtils.nextId());
        }
        try {
            //处理封面图片
            if (!sysDiskFileService.isTmpFile(sysNews.getCover())) {
                //将临时图片移入正式图片库
                String fileName = sysDiskFileService.keepTmpByName(FileDir.NEWS+"/cover", sysNews.getCover());
                sysNews.setCover(fileName);
            }
            sysNews.fix();
            String fileName = OssUtils.upload(ProjectConfig.getProfile(), FileDir.NEWS, sysNews.getContent(), ".html");
            sysNews.setContent(fileName);
        } catch (Exception e) {
            log.warn("新增新闻时处理内容失败: id={}", sysNews.getId(), e);
        }
        return sysNewsMapper.insert(sysNews) > 0;
    }

    /**
     * 修改系统新闻
     *
     * @param sysNews 系统新闻信息
     * @return 结果
     */
    @Override
    public boolean update(SysNews sysNews) {
        try {
            SysNews oldNews = sysNews.getId() == null ? null : sysNewsMapper.selectById(sysNews.getId());
            if (oldNews == null) {
                return false;
            }
            //处理封面图片
            if (!sysDiskFileService.isTmpFile(sysNews.getCover())) {
                //删除原始图片
                if(!StringUtils.isEmpty(oldNews.getCover())){
                    OssUtils.delete(ProjectConfig.getProfile(), oldNews.getCover());
                }
                //将临时图片移入正式图片库
                String fileName = sysDiskFileService.keepTmpByName(FileDir.NEWS+"/cover", sysNews.getCover());
                sysNews.setCover(fileName);
            }
            // 删除原始文件
            if (oldNews.getContent().endsWith(".html")) {
                OssUtils.delete(ProjectConfig.getProfile(), oldNews.getContent());
            }

            sysNews.fix();
            String fileName = OssUtils.upload(ProjectConfig.getProfile(), FileDir.NEWS, sysNews.getContent(), ".html");
            sysNews.setContent(fileName);
        } catch (Exception e) {
            log.warn("更新新闻时处理内容失败: id={}", sysNews.getId(), e);
        }
        return sysNewsMapper.updateById(sysNews) > 0;
    }

    /**
     * 保存系统新闻
     *
     * @param sysNews 系统新闻信息
     * @return 结果
     */
    @Override
    public boolean save(SysNews sysNews) throws IOException {
        if (sysNews.getId() != null) {
            return update(sysNews);
        }
        return insert(sysNews);
    }

    /**
     * 删除系统新闻信息
     *
     * @param id 系统新闻ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        // TODO: 2023/10/29 删除原始文件
        return sysNewsMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除系统新闻对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        // TODO: 2023/10/29 删除原始文件
        return sysNewsMapper.deleteByIds(ids) > 0;
    }

    /**
     * 获取最新新闻
     *
     * @param num 获取条数
     * @return java.util.List<com.soar.system.domain.SysNews>
     * @author apple
     * @date 2023/5/27 19:41
     */
    @Override
    public List<SysNews> newest(Integer num) {
        return sysNewsMapper.newest(num);
    }

    /**
     * 阅读新闻
     *
     * @param id 新闻ID
     * @return com.soar.system.domain.SysNews
     * @author apple
     * @date 2023/6/19 22:48
     */
    @Override
    public SysNews read(Long id) {
        SysNews news = selectById(id);
        if (news != null) {
            news.viewCntInc();
            sysNewsMapper.updateById(news);
        }
        return news;
    }
}
