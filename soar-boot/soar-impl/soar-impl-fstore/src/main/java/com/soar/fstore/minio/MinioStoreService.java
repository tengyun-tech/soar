package com.soar.fstore.minio;

import com.soar.util.StringUtils;
import com.soar.fstore.IFStoreService;
import io.minio.*;
import io.minio.http.Method;
import lombok.AllArgsConstructor;
import org.apache.commons.io.IOUtils;

import java.io.ByteArrayInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;

/**
 * 资源存储服务实现类
 *
 * @author apple
 * @date 2022/03/23
 */
@AllArgsConstructor
public class MinioStoreService implements IFStoreService {
    /**
     * minio 操作客户端
     */
    private MinioClient minioClient;

    private MinioConfig minioConfig;
    /**
     * 文件访问连接最大超时时间
     */
    private int fileCacheMaxTime;

    @Override
    public String getFileUrl(String sourceUrl) throws IOException {
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(minioConfig.getBucketName()).object(checkPath(sourceUrl)).build());
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder().method(Method.GET).bucket(minioConfig.getBucketName()).object(checkPath(sourceUrl)).build());
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    public boolean uploadFile(String sourceUrl, String destPath) throws IOException {
        try {
            UploadObjectArgs.Builder stream = UploadObjectArgs.builder().bucket(minioConfig.getBucketName())
                    .object(checkPath(destPath)).filename(sourceUrl);

            String contentType = URLConnection.guessContentTypeFromName(destPath);
            if (StringUtils.isNotEmpty(contentType)) {
                stream.contentType(contentType);
            }
            minioClient.uploadObject(stream.build());
        } catch (Exception e) {
            throw new IOException(e);
        }
        return true;
    }

    @Override
    public boolean uploadFile(InputStream source, String destPath) throws IOException {
        try {
            PutObjectArgs.Builder stream = PutObjectArgs.builder().bucket(minioConfig.getBucketName())
                    .object(checkPath(destPath)).stream(source, source.available(), -1);

            String contentType = URLConnection.guessContentTypeFromName(destPath);
            if (StringUtils.isNotEmpty(contentType)) {
                stream.contentType(contentType);
            }

            minioClient.putObject(stream.build());
        } catch (Exception e) {
            throw new IOException(e);
        }
        return true;
    }

    @Override
    public boolean uploadContent(String content, String fileName) throws IOException {
        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(content.getBytes("utf-8"));
            PutObjectArgs.Builder stream = PutObjectArgs.builder().bucket(minioConfig.getBucketName())
                    .object(checkPath(fileName)).stream(bis, bis.available(), -1);

            String contentType = URLConnection.guessContentTypeFromName(fileName);
            if (StringUtils.isNotEmpty(contentType)) {
                stream.contentType(contentType);
            }
            minioClient.putObject(stream.build());
        } catch (Exception e) {
            throw new IOException(e);
        }
        return true;
    }

    @Override
    public void download(String filePath, String localPath) throws IOException {
        try {
            InputStream inputStream = minioClient.getObject(GetObjectArgs.builder().bucket(minioConfig.getBucketName()).object(checkPath(filePath)).build());
            FileOutputStream outputStream = new FileOutputStream(localPath);
            IOUtils.copy(inputStream, outputStream);
            outputStream.close();
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    public boolean delete(String filePath) throws IOException {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(minioConfig.getBucketName()).object(checkPath(filePath)).build());
        } catch (Exception e) {
            throw new IOException(e);
        }
        return true;
    }

    @Override
    public byte[] readBytes(String filePath) throws IOException {
        try {
            InputStream inputStream = minioClient.getObject(GetObjectArgs.builder().bucket(minioConfig.getBucketName()).object(checkPath(filePath)).build());
            return IOUtils.toByteArray(inputStream);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    public String readString(String filePath) throws IOException {
        try {
            InputStream inputStream = minioClient.getObject(GetObjectArgs.builder().bucket(minioConfig.getBucketName()).object(checkPath(filePath)).build());
            return IOUtils.toString(inputStream);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }


    /**
     * 删除目录最前面的/线
     *
     * @param path 路径
     * @return 删除后的路径
     */
    private String checkPath(String path) {
        if (StringUtils.isNotEmpty(path) && path.startsWith("/")) {
            return path.substring(1);
        }
        return path;
    }
}
