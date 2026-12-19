package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.model.TypedResult;
import com.soar.core.config.ProjectConfig;
import com.soar.core.exception.file.FileException;
import com.soar.core.exception.file.IllegalFileException;
import com.soar.core.utils.file.FileUtils;
import com.soar.core.utils.file.MimeTypeUtils;
import com.soar.core.utils.file.OssUtils;
import com.soar.system.domain.SysDiskFile;
import com.soar.system.service.ISysDiskFileService;
import com.soar.util.StringUtils;
import com.soar.web.utils.HttpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件处理接口
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/file")
@Slf4j
@Tag(name = "文件管理")
public class FileController extends SecurityController {
    private final ISysDiskFileService sysDiskFileService;


    public FileController(ISysDiskFileService sysDiskFileService) {
        this.sysDiskFileService = sysDiskFileService;
    }


    /**
     * 上传文件
     *
     * @param file 文件
     * @return 上传结果（包含访问文件地址）
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    public TypedResult<Map<String, Object>> uploadFile(@RequestParam("file") @RequestBody MultipartFile file) {
        try {
            SysDiskFile df = sysDiskFileService.saveTmp(getUserId(), file);
            HashMap<String, Object> ajax = new HashMap<>();
            ajax.put("title", df.getTitle());
            //url 如果在ie中，https网站无法直接访问，会被直接墙
            //解决办法就是把后端的服务也变成https网站，或者是通过nginx代理设置，但是ie还是会抛出错误
            ajax.put("url", df.getUrl());
            ajax.put("fid", df.getId());
            ajax.put("fname", df.getFileName());
            ajax.put("size", df.getLength());
            return TypedResult.success(ajax);
        } catch (Exception e) {
            log.error("上传文件失败", e);
            return TypedResult.error(e.getMessage(), null);
        }
    }


    /**
     * 在线打开文件
     *
     * @param request  请求
     * @param response 响应
     */
    @GetMapping(value = "/view/**")
    @Operation(summary = "在线打开文件")
    public void viewFile(HttpServletRequest request, HttpServletResponse response) {
        String path = "/view/";
        String url = request.getRequestURI();
        int index = url.indexOf(path);
        url = url.substring(index + path.length());
        response.addHeader("Cache-Control", "max-age=604800");
        String contentType = MimeTypeUtils.getContentType(url);
        if (contentType != null) {
            response.addHeader("Content-Type", contentType);
        }
        BufferedOutputStream buff = null;
        try {
            buff = new BufferedOutputStream(response.getOutputStream());
            byte[] bytes = OssUtils.readBytes(url);
            if (bytes != null) {
                buff.write(bytes);
            }
            buff.flush();
        } catch (IOException e) {
            log.warn("在线预览文件失败: url={}", url, e);
        } finally {
            if (buff != null) {
                try {
                    buff.close();
                } catch (IOException e) {
                    log.warn("关闭文件预览输出流失败: url={}", url, e);
                }
            }
        }
    }


    /**
     * 下载文件
     *
     * @param fileName 文件名称
     * @param delete   是否删除
     * @param response 响应
     * @param request  请求
     * @return 下载数据结果
     */
    @GetMapping("/download")
    @Operation(summary = "下载文件", parameters = {
            @Parameter(name = "fileName", description = "文件名称", required = true),
            @Parameter(name = "delete", description = "下载后删除，默认false")
    })
    public void download(
            @RequestParam(value = "fileName") String fileName,
            @RequestParam(value = "delete", required = false, defaultValue = "false") Boolean delete,
            HttpServletResponse response, HttpServletRequest request) {
        try {
            if (!FileUtils.isValidFilename(fileName)) {
                throw new IllegalFileException(StringUtils.format("文件名称({})非法，不允许下载。 ", fileName));
            }
            String filePath = ProjectConfig.getDownloadPath(fileName);
            File f = new File(filePath);

            HttpUtil.download(response, f, delete);
        } catch (FileException e) {
            log.error("下载文件失败， 文件不存在：", e);
            HttpUtil.error(response, "文件不存在：" + fileName);
        } catch (Exception e) {
            log.error("下载文件失败", e);
            HttpUtil.error(response, "下载文件失败：" + e.getMessage());
        }
    }

    /**
     * 删除文件
     *
     * @param fileName 文件名称
     * @return 响应结果
     * @author apple
     * @date 2022/7/2 00:17
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除文件", parameters = {
            @Parameter(name = "fileName", description = "文件名称", required = true)
    })
    public TypedResult<String> fileDelete(@RequestParam("fileName") String fileName) {
        sysDiskFileService.deleteByFileName(fileName);
        boolean ret = OssUtils.delete(ProjectConfig.getProfile(), fileName);
        if (ret) {
            return TypedResult.success("删除成功");
        } else {
            return TypedResult.error("删除失败", null);
        }
    }

}
