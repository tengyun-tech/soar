package com.soar.core.config;

import com.soar.common.constants.Constants;
import com.soar.common.model.ProjectInfo;
import com.soar.util.PathUtil;
import com.soar.util.StringUtils;
import com.soar.core.utils.file.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.SystemUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.stereotype.Component;

import jakarta.validation.constraints.NotNull;

import java.io.File;
import java.io.IOException;

/**
 * 项目信息配置
 *
 * @author apple
 * @date 2022/03/23
 */
@Component
@ConfigurationProperties(prefix = ProjectConfig.PREFIX)
@Slf4j
public class ProjectConfig {
    public static final String PREFIX = "project";
    /**
     * 系统详细信息
     */
    @NestedConfigurationProperty
    private static ProjectInfo projectInfo;

    /**
     * 外部访问地址
     *
     * @author apple
     * @date 2022/8/4 17:02
     */
    private static String externalUrl;
    private static String allowedExtensions;

    /**
     * 文件访问路径，代理服务拦截已这个开头的请求，转到文件存储目录
     *
     * @author apple
     * @date 2023/5/28 11:35
     */
    private static String fileProxyPath;
    /**
     * 文件保存路径
     */
    @NotNull
    private static String profile = "/files/";
    /**
     * 头像保存目录
     */
    public static String AVATAR_FOLDER = "avatar";
    /**
     * 获取地址ip开关
     */
    private static boolean addressEnabled;
    /**
     * 当前模式，dev-开发, prod-产品
     *
     * @author apple
     * @date 2023/3/31 16:53
     */
    private static String mode;

    public static String getProfile() {
        return profile;
    }

    public static String getProfile(String path) {
        if(PathUtil.isAbs(path)){
            return path;
        }
        File file = new File(getProfile(), path);
        return file.getAbsolutePath();
    }

    public static String getMode() {
        return mode;
    }

    public static String[] getAllowedExtensions() {
        return StringUtils.isEmpty(allowedExtensions) ? new String[]{} : allowedExtensions.split(",");
    }

    /**
     * 是不是开发模式
     *
     * @return boolean
     * @author apple
     * @date 2023/7/10 17:53
     */
    public static boolean isDevMode() {
        return Constants.MODE_DEV.equals(mode);
    }

    /**
     * 是不是产品模式
     *
     * @return boolean
     * @author apple
     * @date 2023/7/10 17:53
     */
    public static boolean isProdMode() {
        return Constants.MODE_PROD.equals(mode);
    }

    /**
     * 获取下载路径
     *
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2024/8/1 14:23
     */
    public static String getDownloadPath() {
        return getDownloadPath("");
    }

    /**
     * 获取下载路径
     *
     * @param fileName
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2024/8/1 14:23
     */
    public static String getDownloadPath(String fileName) {
        String name = "download";
        if (!StringUtils.isEmpty(fileName)) {
            name = name + "/" + fileName;
        }
        return getProfile(name);
    }

    public static boolean isAddressEnabled() {
        return addressEnabled;
    }

    /**
     * 获取头像上传路径
     */
    public static String getAvatarPath() {
        return ProjectConfig.getProfile(AVATAR_FOLDER);
    }

    /**
     * 获取上传路径
     */
    public static String getUploadPath() {
        return getProfile("upload");
    }

    /**
     * 获取项目版本
     */
    public static String getVersion() {
        String config = getProjectInfo().getVersion();
        return StringUtils.isNotEmpty(config) && !"null".equals(config) ? config : "0.0.1";
    }

    /**
     * 获取项目名称
     */
    public static String getName() {
        return StringUtils.nvl(getProjectInfo().getName(), "soar");
    }

    public static ProjectInfo getProjectInfo() {
        return ProjectConfig.projectInfo;
    }

    public static String getExternalUrl() {
        return ProjectConfig.externalUrl;
    }

    public static String getFileProxyPath() {
        return ProjectConfig.fileProxyPath;
    }

    public static String relativePath(String path) {
        String root = ProjectConfig.getProfile();
        if (path.startsWith(root)) {
            path = path.substring(root.length());
        }
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        return path;
    }

    public static String absPath(String path) {
        return ProjectConfig.getProfile(path);
    }

    public void setProfile(String profile) {
        if (SystemUtils.IS_OS_WINDOWS) {

        } else if (SystemUtils.IS_OS_LINUX) {
            //如果是linux，那么去除windows下的盘符前缀
            profile = profile.replaceAll("^([a-zA-Z]):", "");
        }
        File pfile = new File(profile);
        try {
            FileUtils.forceMkdir(pfile);
        } catch (IOException e) {
            log.warn("创建项目文件根目录失败: profile={}", profile, e);
        }
        ProjectConfig.profile = pfile.getAbsolutePath();
        log.debug("project.profile: " + ProjectConfig.profile);
    }

    public void setAddressEnabled(boolean addressEnabled) {
        ProjectConfig.addressEnabled = addressEnabled;
    }

    public void setMode(String mode) {
        ProjectConfig.mode = mode;
    }

    public void setProjectInfo(ProjectInfo projectInfo) {
        ProjectConfig.projectInfo = projectInfo;
    }

    public void setExternalUrl(String externalUrl) {
        ProjectConfig.externalUrl = externalUrl;
    }

    public void setFileProxyPath(String fileProxyPath) {
        ProjectConfig.fileProxyPath = fileProxyPath;
    }

    public void setAllowedExtensions(String allowedExtensions) {
        ProjectConfig.allowedExtensions = allowedExtensions;
    }
}
