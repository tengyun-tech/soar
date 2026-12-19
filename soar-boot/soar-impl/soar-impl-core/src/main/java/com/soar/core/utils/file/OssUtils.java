package com.soar.core.utils.file;

import cn.hutool.core.io.FileUtil;
import com.soar.common.config.GlobalConfig;
import com.soar.core.exception.file.FileNameLengthLimitExceededException;
import com.soar.core.exception.file.FileSizeLimitExceededException;
import com.soar.core.exception.file.InvalidExtensionException;
import com.soar.util.Assert;
import com.soar.util.StringUtils;
import com.soar.core.config.ProjectConfig;
import com.soar.util.spring.SpringUtils;
import com.soar.fstore.IFStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.Objects;

/**
 * 资源加载服务
 *
 * @author apple
 * @date 2022/03/23
 */
@Slf4j
public class OssUtils {
    private static IFStoreService resourceService;
    private static ResourceLoader resourceLoader;

    /**
     * 默认大小 50MB
     */
    private static final int DEFAULT_MAX_SIZE = 50;

    /**
     * 默认的文件名最大长度 100
     */
    private static final int DEFAULT_FILE_NAME_LENGTH = 100;

    /**
     * 默认上传的地址
     */
    private static String defaultBaseDir = ProjectConfig.getProfile();

    static {
        if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.enable"))) {
            try {
                resourceService = SpringUtils.getBean(IFStoreService.class);
            } catch (Exception e) {
                log.error("获取IResourceService服务失败,{}", e.getMessage());
            }
        }
        resourceLoader = new DefaultResourceLoader();
    }

    public static void setDefaultBaseDir(String defaultBaseDir) {
        OssUtils.defaultBaseDir = defaultBaseDir;
    }

    public static String getDefaultBaseDir() {
        return defaultBaseDir;
    }

    /**
     * 以默认配置进行文件上传
     *
     * @param file 上传的文件
     * @return 文件名称
     * @throws IOException
     */
    public static String upload(MultipartFile file) throws IOException {
        try {
            return upload(getDefaultBaseDir(), "", file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    /**
     * 根据文件路径上传
     *
     * @param baseDir 相对应用的基目录
     * @param file    上传的文件
     * @return 文件名称
     * @throws IOException
     */
    public static String upload(String baseDir, MultipartFile file) throws IOException {
        try {
            return upload(baseDir, "", file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    /**
     * 根据文件路径上传
     *
     * @param baseDir 相对应用的基目录
     * @param dir     存放目录
     * @param file    上传的文件
     * @return 文件名称
     * @throws IOException
     */
    public static String upload(String baseDir, String dir, MultipartFile file) throws IOException {
        try {
            return upload(baseDir, dir, file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    /**
     * 文件上传
     *
     * @param baseDir 相对应用的基目录
     * @param dir     存放目录
     * @param file    上传的文件
     * @return 返回上传成功的文件名
     * @throws FileSizeLimitExceededException       如果超出最大大小
     * @throws FileNameLengthLimitExceededException 文件名太长
     * @throws IOException                          比如读写文件出错时
     * @throws InvalidExtensionException            文件校验异常
     */
    public static String upload(String baseDir, String dir, MultipartFile file, String[] allowedExtension) throws FileSizeLimitExceededException, IOException, FileNameLengthLimitExceededException, InvalidExtensionException {
        int fileNameLength = Objects.requireNonNull(file.getOriginalFilename()).length();
        if (fileNameLength > OssUtils.DEFAULT_FILE_NAME_LENGTH) {
            throw new FileNameLengthLimitExceededException(OssUtils.DEFAULT_FILE_NAME_LENGTH);
        }
        if (!new File(baseDir).exists()) {
            FileUtils.forceMkdir(new File(baseDir));
        }
        int maxSize = GlobalConfig.getConfigInt("fstore.max-size", DEFAULT_MAX_SIZE);
        FileUtils.assertAllowed(file, allowedExtension, maxSize);
        String fileName = makeFileName(dir, FileUtils.getExtension(file));
        if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.enable")) && resourceService != null) {
            resourceService.uploadFile(file.getInputStream(), fileName);
            if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.cache-enable"))) {
                writeToFile(baseDir, fileName, file);
            }
        } else {
            writeToFile(baseDir, fileName, file);
        }
        return fileName;
    }

    public static String upload(String baseDir, String dir, String content, String suffix) throws IOException {
        if (!new File(baseDir).exists()) {
            FileUtils.forceMkdir(new File(baseDir));
        }
        String fileName = makeFileName(dir, suffix);
        if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.enable")) && resourceService != null) {
            resourceService.uploadContent(content, fileName);
            if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.cache-enable"))) {
                writeToFile(baseDir, fileName, content);
            }
        } else {
            writeToFile(baseDir, fileName, content);
        }
        return fileName;
    }
    public static String upload(String baseDir, String dir, byte[] content, String suffix) throws IOException {
        String fileName = makeFileName(dir, suffix);
        return upload(baseDir, fileName, content);
    }
    public static String upload(String baseDir, String fileName, byte[] content) throws IOException {
        if (!new File(baseDir).exists()) {
            FileUtils.forceMkdir(new File(baseDir));
        }
        if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.enable")) && resourceService != null) {
            resourceService.uploadFile(new ByteArrayInputStream(content), fileName);
            if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.cache-enable"))) {
                writeToFile(baseDir, fileName, content);
            }
        } else {
            writeToFile(baseDir, fileName, content);
        }
        return fileName;
    }

    public static void writeToFile(String baseDir, String fileName, MultipartFile file) throws IOException {
        File desc = FileUtils.getAbsoluteFile(baseDir, fileName);
        file.transferTo(desc);
    }

    /**
     * 保存到本地文件
     *
     * @param baseDir
     * @param fileName
     * @param content
     * @return void
     * @author yangzn
     * @date 2023/10/28 11:21
     */
    public static void writeToFile(String baseDir, String fileName, String content) throws IOException {
        File desc = FileUtils.getAbsoluteFile(baseDir, fileName);
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(desc), "utf-8"));
        bw.write(content);
        bw.close();
    }

    public static void writeToFile(String baseDir, String fileName, byte[] content) throws IOException {
        File desc = FileUtils.getAbsoluteFile(baseDir, fileName);
        FileOutputStream fos = new FileOutputStream(desc);
        fos.write(content);
        fos.close();
    }

    /**
     * 读取文件内容
     *
     * @param filePath 源文件地址
     * @return 文件的字节数组
     * @throws IOException IOException
     */
    public static byte[] readBytes(String filePath) throws IOException {
        byte[] bytes = null;
        try {
            Assert.isNotNull(filePath);
            String local = ProjectConfig.getProfile(filePath);
            log.debug("文件地址：" + local);
            Resource resource = resourceLoader.getResource("file:" + local);
            log.debug("本地是否存在缓存：" + resource.exists());
            if (resource.exists()) {
                bytes = FileUtils.getBytesByFile(resource.getFile());
            } else {
                if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.enable")) && resourceService != null) {
                    bytes = resourceService.readBytes(filePath);
                    if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.cache-enable"))) {
                        FileUtil.writeBytes(bytes, local);
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return bytes;
    }

    /**
     * 读取文本文件内容
     *
     * @param fileName
     * @return java.lang.String
     * @author yangzn
     * @date 2023/10/28 11:37
     */
    public static String readContent(String fileName) {
        String content = null;
        try {
            Assert.isNotNull(fileName);
            String local = ProjectConfig.getProfile(fileName);
            log.debug("文件地址：" + local);
            Resource resource = resourceLoader.getResource("file:" + local);
            log.debug("本地是否存在缓存：" + resource.exists());
            if (resource.exists()) {
                content = FileUtils.readFileToString(resource.getFile());
            } else {
                if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.enable")) && resourceService != null) {
                    content = resourceService.readString(fileName);
                    if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.cache-enable"))) {
                        FileUtil.writeString(content, local, "utf-8");
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return content;
    }

    /**
     * 文件下载
     *
     * @param filePath 源文件地址
     * @throws IOException
     */
    public static String download(String filePath) throws IOException {
        try {
            Assert.isNotNull(filePath);
            String local = ProjectConfig.getProfile(filePath);
            log.debug("图片地址：" + local);
            //查看本地是否存在缓存
            Resource resource = resourceLoader.getResource("file:" + local);
            //如果存在缓存，则直接返回，不存在，则下一步
            if (!resource.exists()) {
                //如果开启了文件服务器
                if (Boolean.parseBoolean(GlobalConfig.getConfig("fstore.enable")) && resourceService != null) {
                    //从文件服务器获取文件
                    resourceService.download(filePath, local);
                    return local;
                }
            }
        } catch (Exception e) {
            log.error("文件读取异常: filePath={}", filePath, e);
        }
        return null;
    }

    /**
     * 删除文件
     *
     * @param baseDir 根文件夹
     * @param fileName 文件名称
     * @return boolean
     * @author apple
     * @date 2022/7/2 00:17
     */
    public static boolean delete(String baseDir, String fileName) {
        if (StringUtils.isEmpty(fileName)) {
            return false;
        }
        //删除缓存
        if (baseDir != null && baseDir.endsWith("/")) {
            baseDir = baseDir.substring(0, baseDir.length() - 1);
        }
        if (fileName != null && fileName.startsWith("/")) {
            fileName = fileName.substring(1);
        }
        String local = baseDir + File.separator + fileName;
        try {
            //删除缓存
            FileUtils.deleteFile(local);
            if (resourceService != null) {
                return resourceService.delete(fileName);
            }
            return true;
        } catch (IOException e) {
            log.warn("删除文件失败: baseDir={}, fileName={}", baseDir, fileName, e);
            return false;
        }
    }

    public static String makeFileName(String dir, String suffix) {
        if (!suffix.startsWith(".")) {
            suffix = "." + suffix;
        }
        return dir + "/" + StringUtils.genUUID() + suffix;
    }
}
