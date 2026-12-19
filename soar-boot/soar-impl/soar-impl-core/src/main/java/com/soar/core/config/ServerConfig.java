package com.soar.core.config;

import com.soar.util.StringUtils;
import com.soar.util.servlet.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * 服务相关配置
 *
 * @author apple
 * @date 2022/03/23
 */
@Component
public class ServerConfig {
    /**
     * 获取完整的请求路径，包括：域名，端口，上下文访问路径，以/结尾
     *
     * @return 服务地址
     */
    public String getExternalUrl() {
        String url = ProjectConfig.getExternalUrl();
        if (StringUtils.isEmpty(url)) {
            HttpServletRequest request = ServletUtils.getRequest();
            url = getDomain(request);
        }
        if (!url.endsWith("/")) {
            url += "/";
        }
        return url;
    }

    /**
    * 获取文件访问地址绝对路径，以/结尾

    * @return java.lang.String
    * @author apple
    * @date 2023/5/28 11:32
    */
    public String getFileAbsUrl(String fileName){
        return getExternalUrl() + getFilePreviewUrl(fileName);
    }

    public String getFilePreviewUrl(String fileName){
        //文件访问路径，代理服务拦截已这个开头的请求，转到文件存储目录
        String proxyPath = ProjectConfig.getFileProxyPath();
        if(StringUtils.isEmpty(proxyPath)) {
            proxyPath = "/file/view/";
        }else{
            if(!proxyPath.endsWith("/")){
                proxyPath += "/";
            }
        }
        if(fileName==null){
            fileName = "";
        }
        return proxyPath + fileName;
    }

    public String getFileDownloadUrl(String fileName){
        //文件访问路径，代理服务拦截已这个开头的请求，转到文件存储目录
        String proxyPath = ProjectConfig.getFileProxyPath();
        if(StringUtils.isEmpty(proxyPath)) {
            proxyPath = "/file/download/";
        }else{
            if(!proxyPath.endsWith("/")){
                proxyPath += "/";
            }
        }
        if(fileName==null){
            fileName = "";
        }
        return proxyPath + fileName;
    }

    public static String getDomain(HttpServletRequest request) {
        StringBuffer url = request.getRequestURL();
        String contextPath = request.getServletContext().getContextPath();
        return url.delete(url.length() - request.getRequestURI().length(), url.length()).append(contextPath).toString();
    }
}
