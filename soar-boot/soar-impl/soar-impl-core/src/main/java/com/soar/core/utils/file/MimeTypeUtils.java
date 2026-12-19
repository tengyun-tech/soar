package com.soar.core.utils.file;

import java.util.Arrays;
import java.util.stream.Stream;

/**
 * 媒体类型工具类
 *
 * @author apple
 * @date 2022/03/23
 */
public class MimeTypeUtils extends org.springframework.util.MimeTypeUtils {
    public static final String IMAGE_PNG = "image/png";

    public static final String IMAGE_JPG = "image/jpg";

    public static final String IMAGE_JPEG = "image/jpeg";

    public static final String IMAGE_BMP = "image/bmp";

    public static final String IMAGE_GIF = "image/gif";

    public static final String[] IMAGE_EXTENSION = {"bmp", "gif", "jpg", "jpeg", "png", "svg"};

    public static final String[] FLASH_EXTENSION = {"swf", "flv"};

    public static final String[] MEDIA_EXTENSION = {"swf", "flv", "mp3", "wav", "wma", "wmv", "mid", "avi", "mpg",
            "asf", "rm", "rmvb", "mpeg", "mp4"};

    public static final String[] DOC_EXTENSION = {
            // word excel powerpoint
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "html", "htm", "txt",
            // 压缩文件
            "rar", "zip", "gz", "bz2",
            // pdf
            "pdf", "ofd",
            // Report
            "jasper", "jrxml", "xml"
    };

    public static final String[] DEFAULT_ALLOWED_EXTENSION = {
            //image
            "bmp", "gif", "jpg", "jpeg", "png", "svg",
            //media
            "swf", "flv", "mp3", "wav", "wma", "wmv", "mid", "avi", "mpg",
            "asf", "rm", "rmvb", "mpeg", "mp4",
            // word excel powerpoint
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "html", "htm", "txt",
            // 压缩文件
            "rar", "zip", "gz", "bz2",
            // pdf
            "pdf", "ofd",
            // Report
            "jasper", "jrxml", "xml"
    };

    public static String getExtension(String prefix) {
        return switch (prefix) {
            case IMAGE_PNG -> "png";
            case IMAGE_JPG -> "jpg";
            case IMAGE_JPEG -> "jpeg";
            case IMAGE_BMP -> "bmp";
            case IMAGE_GIF -> "gif";
            default -> "";
        };
    }

    public static String getContentType(String url) {
        String suffix = url.substring(url.lastIndexOf(".") + 1);
        if ("svg".equals(suffix)) {
            return "image/svg+xml";
        } else if ("jpg".equals(suffix) || "jpeg".equals(suffix)) {
            return "image/jpeg";
        } else if ("png".equals(suffix)) {
            return "image/png";
        } else if ("gif".equals(suffix)) {
            return "image/gif";
        } else if ("bmp".equals(suffix)) {
            return "image/bmp";
        } else if ("txt".equals(suffix)) {
            return "text/plain";
        } else if ("html".equals(suffix) || "htm".equals(suffix)) {
            return "text/html";
        } else if ("css".equals(suffix)) {
            return "text/css";
        } else if ("xml".equals(suffix)) {
            return "text/xml";
        } else if ("json".equals(suffix)) {
            return "application/json";
        } else if ("swf".equals(suffix)) {
            return "application/x-shockwave-flash";
        } else if ("flv".equals(suffix)) {
            return "video/x-flv";
        } else if ("mp3".equals(suffix)) {
            return "audio/mp3";
        } else if ("mp4".equals(suffix)) {
            return "video/mp4";
        } else if ("wav".equals(suffix)) {
            return "audio/wav";
        } else if ("wma".equals(suffix)) {
            return "audio/x-ms-wma";
        } else if ("wmv".equals(suffix)) {
            return "video/x-ms-wmv";
        } else if ("mid".equals(suffix)) {
            return "audio/midi";
        } else if ("avi".equals(suffix)) {
            return "video/x-msvideo";
        } else if ("mpg".equals(suffix)) {
            return "video/mpeg";
        } else if ("asf".equals(suffix)) {
            return "video/x-ms-asf";
        } else if ("rm".equals(suffix)) {
            return "video/x-ms-rm";
        } else if ("rmvb".equals(suffix)) {
            return "video/x-ms-rmvb";
        } else if ("mpeg".equals(suffix)) {
            return "video/mpeg";
        } else if ("doc".equals(suffix)) {
            return "application/msword";
        } else if ("docx".equals(suffix)) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        } else if ("xls".equals(suffix)) {
            return "application/vnd.ms-excel";
        } else if ("xlsx".equals(suffix)) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.template";
        } else if ("ppt".equals(suffix)) {
            return "application/vnd.ms-powerpoint";
        } else if ("pptx".equals(suffix)) {
            return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        } else if ("rar".equals(suffix)) {
            return "application/x-rar-compressed";
        } else if ("zip".equals(suffix)) {
            return "application/zip";
        } else if ("gz".equals(suffix)) {
            return "application/x-gzip";
        } else if ("bz2".equals(suffix)) {
            return "application/x-bzip2";
        } else if ("pdf".equals(suffix)) {
            return "application/pdf";
        } else if ("ofd".equals(suffix)) {
            return "application/ofd";
        } else if ("jrxml".equals(suffix)) {
            return "application/xml";
        } else if ("jasper".equals(suffix)) {
            return "application/x-jasper";
        }
        return null;
    }
}
