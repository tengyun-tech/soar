package com.soar.fstore.disk;

import com.soar.util.StringUtils;
import com.soar.fstore.IFStoreService;
import org.apache.commons.io.FileUtils;

import java.io.*;
import java.nio.charset.Charset;

/**
 * 资源存储服务实现类
 *
 * @author apple
 * @date 2022/03/23
 */
public class DiskStoreService implements IFStoreService {

    private final DiskConfig diskConfig;

    public DiskStoreService(DiskConfig diskConfig) {
        this.diskConfig = diskConfig;
        if (StringUtils.isEmpty(this.diskConfig.getBasePath())) {
            this.diskConfig.setBasePath("./");
        }
        File dir = new File(this.diskConfig.getBasePath());
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    public String getFileUrl(String sourceUrl) throws IOException {
        return fixFileName(sourceUrl).getAbsolutePath();
    }

    @Override
    public boolean uploadFile(String sourceUrl, String destPath) throws IOException {
        try {
            FileUtils.copyFile(new File(sourceUrl), fixFileName(destPath));
        } catch (Exception e) {
            throw new IOException(e);
        }
        return true;
    }

    @Override
    public boolean uploadFile(InputStream source, String destPath) throws IOException {
        try {
            FileOutputStream fos = new FileOutputStream(fixFileName(destPath));
            int len = 0;
            byte[] buffer = new byte[1024];
            while ((len = source.read(buffer, 0, 1024)) > 0) {
                fos.write(buffer, 0, len);
            }
            fos.close();
        } catch (Exception e) {
            throw new IOException(e);
        }
        return true;
    }

    @Override
    public boolean uploadContent(String content, String fileName) throws IOException {
        try {
            FileUtils.writeStringToFile(fixFileName(fileName), content);
        } catch (Exception e) {
            throw new IOException(e);
        }
        return true;
    }

    @Override
    public void download(String filePath, String localPath) throws IOException {
        try {
            FileUtils.copyFile(fixFileName(filePath), new File(localPath));
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    public boolean delete(String filePath) throws IOException {
        try {
            File file = fixFileName(filePath);
            if (file.exists()) {
                FileUtils.forceDelete(file);
                return true;
            }
            throw new FileNotFoundException(filePath);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    public byte[] readBytes(String filePath) throws IOException {
        try {
            File file = fixFileName(filePath);
            if (file.exists()) {
                return FileUtils.readFileToByteArray(file);
            }
            throw new FileNotFoundException(filePath);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    public String readString(String filePath) throws IOException {
        try {
            File file = fixFileName(filePath);
            if (file.exists()) {
                return FileUtils.readFileToString(file, Charset.forName("utf-8"));
            }
            throw new FileNotFoundException(filePath);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    private File fixFileName(String fileName) {
        return new File(diskConfig.getBasePath(), fileName);
    }
}
