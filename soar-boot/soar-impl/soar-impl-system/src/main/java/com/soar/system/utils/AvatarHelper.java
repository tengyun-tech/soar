package com.soar.system.utils;

import com.soar.core.config.ProjectConfig;
import com.soar.core.config.ServerConfig;
import com.soar.core.utils.file.FileUtils;
import com.soar.core.utils.file.OssUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;

@Slf4j
public class AvatarHelper {
    private final Long userId;
    private String avatarFile;
    private ServerConfig serverConfig;

    public AvatarHelper(Long userId) {
        this.userId = userId;
        File dir = new File(ProjectConfig.getAvatarPath());
        if (!dir.exists()) {
            if (dir.mkdirs()) {
                throw new RuntimeException("生成avatar保存目录失败");
            }
        }
    }

    public AvatarHelper setAvatarFile(String avatarFile) {
        this.avatarFile = avatarFile;
        return this;
    }

    public AvatarHelper setServerConfig(ServerConfig serverConfig) {
        this.serverConfig = serverConfig;
        return this;
    }

    private File getSrcFile() {
        return new File(ProjectConfig.getProfile(avatarFile));
    }

    private File getDestFile() {
        return new File(ProjectConfig.getProfile(), getDestFileName());
    }

    private String getDestFileName() {
        return new File(ProjectConfig.getAvatarPath(), String.valueOf(userId)).getAbsolutePath();
    }

    /**
     * 保存临时图片到头像保存路径下
     *
     * @author apple
     * @date 2023/7/24 09:44
     */
    public void saveAvatar() throws Exception {
        try {
            File srcFile = getSrcFile();
            File destFile = getDestFile();
            if (destFile.exists()) {
                if (destFile.delete()) {
                    throw new Exception("原始文件(" + destFile.getAbsoluteFile() + ")无法删除");
                }
            }
            FileUtils.moveFile(srcFile, destFile);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new Exception("保存文件到头像目录失败，" + e.getMessage());
        }
    }

    public String getAvatarUrl() {
        if (this.serverConfig == null) {
            return "";
        }
        return serverConfig.getFilePreviewUrl(this.getDestFileName());
    }

    public void showAvatar(HttpServletResponse response) {
        String url = getDestFileName();
        response.addHeader("Cache-Control", "max-age=604800");
        try (BufferedOutputStream buff = new BufferedOutputStream(response.getOutputStream())) {
            byte[] bytes = OssUtils.readBytes(url);
            if (bytes != null) {
                buff.write(bytes);
            }
            buff.flush();
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }
    }
}
