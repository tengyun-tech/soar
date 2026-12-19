package com.soar.core.utils.file;

import com.soar.core.config.ProjectConfig;
import com.soar.core.exception.file.FileSizeLimitExceededException;
import com.soar.core.exception.file.InvalidExtensionException;
import com.soar.util.DateUtils;
import com.soar.crypto.PasswordEncoder;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 文件操作工具类
 *
 * @author apple
 * @date 2022/03/23
 */
public class FileUtils extends org.apache.commons.io.FileUtils {
    private static final Logger log = LoggerFactory.getLogger(FileUtils.class);

    public static String FILENAME_PATTERN = "[a-zA-Z0-9_\\-\\|\\.\\u4e00-\\u9fa5]+";

    /**
     * 得到图片字节流 数组大小
     */
    public static byte[] readStream(InputStream inStream) throws Exception {
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len = -1;
        while ((len = inStream.read(buffer)) != -1) {
            outStream.write(buffer, 0, len);
        }
        outStream.close();
        inStream.close();
        return outStream.toByteArray();
    }

    /**
     * 将文件转换成Byte数组
     *
     * @param file
     * @return
     */
    public static byte[] getBytesByFile(File file) {
        try {
            FileInputStream fis = new FileInputStream(file);
            ByteArrayOutputStream bos = new ByteArrayOutputStream(1000);
            byte[] b = new byte[1000];
            int n;
            while ((n = fis.read(b)) != -1) {
                bos.write(b, 0, n);
            }
            fis.close();
            byte[] data = bos.toByteArray();
            bos.close();
            return data;
        } catch (Exception e) {
            log.warn("读取文件字节数组失败: file={}", file == null ? "null" : file.getAbsolutePath(), e);
        }
        return null;
    }

    /**
     * MultipartFile转File
     *
     * @param param
     * @return
     */
    public static File transfer(MultipartFile param) {
        if (!param.isEmpty()) {
            File file = null;
            try {
                InputStream in = param.getInputStream();
                file = new File(Objects.requireNonNull(param.getOriginalFilename()));
                inputStreamToFile(in, file);
                return file;
            } catch (Exception e) {
                log.warn("MultipartFile 转本地文件失败: filename={}", param.getOriginalFilename(), e);
                return file;
            }
        }
        return null;
    }

    /**
     * 获取指定文件的输入流
     *
     * @param logoPath 文件的路径
     * @return
     */
    public static InputStream getResourceAsStream(String logoPath) {
        return FileUtils.class.getResourceAsStream(logoPath);
    }

    /**
     * 将InputStream写入到File中
     *
     * @param ins
     * @param file
     * @throws IOException
     */
    public static void inputStreamToFile(InputStream ins, File file) throws IOException {
        OutputStream os = new FileOutputStream(file);
        int bytesRead = 0;
        byte[] buffer = new byte[8192];
        while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
            os.write(buffer, 0, bytesRead);
        }
        os.close();
        ins.close();
    }


    /**
     * 判断MIME类型是否是允许的MIME类型
     *
     * @param extension
     * @param allowedExtension
     * @return
     */
    public static boolean isAllowedExtension(String extension, String[] allowedExtension) {
        if (StringUtils.isEmpty(extension)) {
            return true;
        }
        for (String str : allowedExtension) {
            if (str.equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }


    /**
     * 获取文件名的后缀
     *
     * @param file 表单文件
     * @return 后缀名
     */
    public static String getExtension(MultipartFile file) {
        String extension = getExtension(file.getOriginalFilename());
        if (!StringUtils.hasLength(extension)) {
            extension = MimeTypeUtils.getExtension(Objects.requireNonNull(file.getContentType()));
        }
        return extension;
    }

    public static String getExtension(String fileName) {
        return FilenameUtils.getExtension(fileName);
    }


    /**
     * 文件大小校验
     *
     * @param file             上传的文件
     * @param allowedExtension 允许的文件类型
     * @param maxSize          文件大小，单位MB
     * @return void
     * @author Tengyun Tech
     * @date 2024/3/21 15:15
     */
    public static void assertAllowed(MultipartFile file, String[] allowedExtension, long maxSize)
            throws FileSizeLimitExceededException, InvalidExtensionException {
        long size = file.getSize();
        if (maxSize > 0 && size > maxSize * 1024 * 1024) {
            throw new FileSizeLimitExceededException(size, maxSize);
        }

        String filename = file.getOriginalFilename();
        String extension = FileUtils.getExtension(file);
        String[] customAllowed = ProjectConfig.getAllowedExtensions();

        List<String> list = new ArrayList<>();
        if (allowedExtension != null) {
            list.addAll(Arrays.asList(allowedExtension));
        }
        list.addAll(Arrays.asList(customAllowed));
        String[] allowed = list.toArray(new String[0]);
        if (allowed.length > 0 && !FileUtils.isAllowedExtension(extension, allowed)) {
            if (allowedExtension == MimeTypeUtils.IMAGE_EXTENSION) {
                throw new InvalidExtensionException.InvalidImageExtensionException(allowedExtension, extension,
                        filename);
            } else if (allowedExtension == MimeTypeUtils.FLASH_EXTENSION) {
                throw new InvalidExtensionException.InvalidFlashExtensionException(allowedExtension, extension,
                        filename);
            } else if (allowedExtension == MimeTypeUtils.MEDIA_EXTENSION) {
                throw new InvalidExtensionException.InvalidMediaExtensionException(allowedExtension, extension,
                        filename);
            } else {
                throw new InvalidExtensionException(allowedExtension, extension, filename);
            }
        }
    }


    /**
     * 编码文件名
     */
    public static String encodingFilename(String filename) {
        filename = filename.replace("_", " ");
        filename = PasswordEncoder.hash(filename + System.nanoTime());
        return filename;
    }

    /**
     * 编码文件名
     */
    public static String extractFilename(MultipartFile file) {
        String filename = file.getOriginalFilename();
        String extension = FileUtils.getExtension(file);
        filename = DateUtils.datePath() + "/" + FileUtils.encodingFilename(filename) + "." + extension;
        return filename;
    }

    public static File getAbsoluteFile(String uploadDir, String filename) throws IOException {
        String fname = uploadDir + File.separator + filename;
        if (filename.startsWith(uploadDir)) {
            fname = filename;
        }
        File desc = new File(fname);

        if (!desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs();
        }
        if (!desc.exists()) {
            desc.createNewFile();
        }
        return desc;
    }

    /**
     * 文件名称验证
     *
     * @param filename 文件名称
     * @return true 正常 false 非法
     */
    public static boolean isValidFilename(String filename) {
        return filename.matches(FILENAME_PATTERN);
    }

    /**
     * 下载文件名重新编码
     *
     * @param request  请求对象
     * @param fileName 文件名
     * @return 编码后的文件名
     */
    public static String setFileDownloadHeader(HttpServletRequest request, String fileName)
            throws UnsupportedEncodingException {
        final String agent = request.getHeader("USER-AGENT");
        String filename = fileName;
        if (agent.contains("MSIE")) {
            // IE浏览器
            filename = URLEncoder.encode(filename, "utf-8");
            filename = filename.replace("+", " ");
        } else if (agent.contains("Firefox")) {
            // 火狐浏览器
            filename = new String(fileName.getBytes(), "ISO8859-1");
        } else if (agent.contains("Chrome")) {
            // google浏览器
            filename = URLEncoder.encode(filename, "utf-8");
        } else {
            // 其它浏览器
            filename = URLEncoder.encode(filename, "utf-8");
        }
        return filename;
    }

    /**
     * 输出指定文件的byte数组
     *
     * @param filePath 文件路径
     * @param os       输出流
     * @return
     */
    public static void writeBytes(String filePath, OutputStream os) throws IOException {
        FileInputStream fis = null;
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new FileNotFoundException(filePath);
            }
            fis = new FileInputStream(file);
            byte[] b = new byte[1024];
            int length;
            while ((length = fis.read(b)) > 0) {
                os.write(b, 0, length);
            }
        } finally {
            if (os != null) {
                try {
                    os.close();
                } catch (IOException e1) {
                    log.warn("关闭输出流失败: filePath={}", filePath, e1);
                }
            }
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e1) {
                    log.warn("关闭文件输入流失败: filePath={}", filePath, e1);
                }
            }
        }
    }

    /**
     * 删除文件
     *
     * @param filePath 文件
     * @return
     */
    public static boolean deleteFile(String filePath) {
        boolean flag = false;
        File file = new File(filePath);
        // 路径为文件且不为空则进行删除
        if (file.isFile() && file.exists()) {
            file.delete();
            flag = true;
        }
        return flag;
    }

    public static String pathJoin(String path1, String path2) {
        if (path1.endsWith("/")) {
            path1 = path1.substring(0, path1.length() - 1);
        }
        if (path1.endsWith("\\")) {
            path1 = path1.substring(0, path1.length() - 2);
        }
        if (path2.startsWith("/")) {
            path2 = path2.substring(1);
        }
        if (path2.startsWith("//")) {
            path2 = path2.substring(2);
        }
        return path1 + File.separator + path2;
    }

    public static OutputStream openFile(String fileName) throws FileNotFoundException {
        File file = new File(fileName);
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        return new FileOutputStream(file);
    }

    public static String getSimpleName(File file) {
        String name = file.getName();
        if (name.lastIndexOf(".") > -1) {
            return name.substring(0, name.lastIndexOf("."));
        }
        return name;
    }

    public static List<String> walk(File file, String[] extension) {
        List<String> list = new ArrayList<>();
        if (file.isFile()) {
            String ext = getExtension(file.getName());
            if (Arrays.asList(extension).contains(ext)) {
                list.add(file.getAbsolutePath());
            }
        } else {
            File[] files = file.listFiles();
            if (files != null) {
                for (File f : files) {
                    list.addAll(walk(f, extension));
                }
            }
        }
        return list;
    }
}
