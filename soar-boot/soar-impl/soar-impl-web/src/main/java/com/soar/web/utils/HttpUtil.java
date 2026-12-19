package com.soar.web.utils;

import com.alibaba.fastjson.JSONObject;
import com.soar.common.model.TypedResult;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
public class HttpUtil {
    private static final int DOWNLOAD_BUFFER_SIZE = 8192;

    public static void download(HttpServletResponse response, File file, boolean isDel) throws IOException {
        if (!file.exists()) {
            throw new FileNotFoundException("文件不存在");
        }
        response.reset();

        String fileName = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8);
        response.addHeader("Access-Control-Allow-Origin", "*");
        response.addHeader("Access-Control-Expose-Headers", "content-Disposition");
        response.setHeader("content-Disposition", "attachment; filename=\"" + fileName + "\"");
        response.setContentLengthLong(file.length());
        response.setContentType("application/octet-stream; charset=UTF-8");

        try (InputStream inputStream = new BufferedInputStream(new FileInputStream(file))) {
            IOUtils.copyLarge(inputStream, response.getOutputStream(), new byte[DOWNLOAD_BUFFER_SIZE]);
            response.flushBuffer();
        } finally {
            if (isDel && !file.delete()) {
                log.warn("下载后删除文件失败: {}", file.getAbsolutePath());
            }
        }
    }

    public static void error(HttpServletResponse response, String message) {
        try {
            byte[] data = JSONObject.toJSON(TypedResult.error(message, null)).toString().getBytes(StandardCharsets.UTF_8);
            response.addHeader("Access-Control-Allow-Origin", "*");
            response.addHeader("Access-Control-Expose-Headers", "content-Disposition");
            response.addHeader("content-Length", "" + data.length);
            response.setContentType("application/json; charset=UTF-8");
            IOUtils.write(data, response.getOutputStream());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }
}
