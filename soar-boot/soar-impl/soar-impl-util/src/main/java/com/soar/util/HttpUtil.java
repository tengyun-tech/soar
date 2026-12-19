package com.soar.util;

import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.entity.mime.content.StringBody;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.*;
import java.io.*;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 通用http发送方法
 *
 * @author apple
 * @date 2022/03/23
 */
public class HttpUtil {
    private static final Logger log = LoggerFactory.getLogger(HttpUtil.class);

    private static class TrustAnyTrustManager implements X509TrustManager {
        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[]{};
        }
    }

    private static class TrustAnyHostnameVerifier implements HostnameVerifier {
        @Override
        public boolean verify(String hostname, SSLSession session) {
            return true;
        }
    }

    private static String buildParam(Map<String,String> params){
        if(params==null||params.size()==0){
            return "";
        }
        String p = "";
        for(String key : params.keySet()) {
            p += "&" + key + "=" + params.get(key);
        }
        p  = p.substring(1);
        return p;
    }

    private static UrlEncodedFormEntity map2entity(Map<String,String> map) throws UnsupportedEncodingException {
        if(map == null || map.size()==0){
            return null;
        }
        List<NameValuePair> formParams = new ArrayList<NameValuePair>();
        for(String key : map.keySet()){
            formParams.add(new BasicNameValuePair(key, map.get(key)));
        }
        return new UrlEncodedFormEntity(formParams, "UTF-8");
    }

    /**
     * 发送 get请求
     *
     * @param url
     * @return
     */
    public static String get(String url){
        return get(url, null);
    }

    public static JSONObject getJson(String url){
        String str = get(url);
        return JSONObject.parseObject(str);
    }

    /**
     * 发送 get请求
     *
     * @param url
     * @param params
     * @return
     */
    public static String get(String url, Map<String,String> params) {
        CloseableHttpClient httpclient = null;
        try {
            httpclient = getHttpClient(url);
            String paramStr = buildParam(params);
            if(!StringUtils.isEmpty(paramStr)) {
                if (url.indexOf("?") > 0) {
                    url += "&" + paramStr;
                }else {
                    url += "?" + paramStr;
                }
            }
            // 创建httpget.
            HttpGet httpget = new HttpGet(url);
            log.debug("executing request {}", httpget.getURI());
            // 执行get请求.
            CloseableHttpResponse response = httpclient.execute(httpget);
            try {
                // 获取响应实体
                HttpEntity entity = response.getEntity();
                String result = EntityUtils.toString(entity);
                // 打印响应状态
                log.debug("response status {}", response.getStatusLine());
                if (entity != null) {
                    // 打印响应内容长度
                    log.debug("response content length: {}", entity.getContentLength());
                    // 打印响应内容
                    log.debug("response content: {}", result);
                }
                return result;
            } finally {
                response.close();
            }
        } catch (Exception e) {
            log.error("发送失败",e);
        } finally {
            // 关闭连接,释放资源
            try {
                if(httpclient!=null) {
                    httpclient.close();
                }
            } catch (IOException e) {
                log.warn("关闭 HTTP 客户端失败: url={}", url, e);
            }
        }
        return "";
    }

    /**
     * 发送 post请求访问本地应用并根据传递参数不同返回不同结果
     *
     * @param url
     * @param params
     * @return
     */
    public static String postForm(String url, Map<String,String> params) {
        return postForm(url, params, null);
    }

    /**
     * 发送 post请求访问本地应用并根据传递参数不同返回不同结果
     *
     * @param url
     * @param params
     * @param headers
     * @return
     */
    public static String postForm(String url, Map<String,String> params,Map<String,String> headers) {
        // 创建默认的httpClient实例.
        CloseableHttpClient httpclient = null;
        try {
            httpclient = getHttpClient(url);
            // 创建httppost
            HttpPost httppost = new HttpPost(url);
            UrlEncodedFormEntity uefEntity = map2entity(params);
            if(uefEntity!=null) {
                httppost.setEntity(uefEntity);
            }
            if(headers!=null && !headers.isEmpty()){
                for(String key : headers.keySet()){
                    String value = headers.get(key);
                    httppost.setHeader(key, value);
                }
            }

            log.debug("请求地址："+ url);
            CloseableHttpResponse response = httpclient.execute(httppost);
            try {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    String result = EntityUtils.toString(entity, "UTF-8");
                    log.debug("返回结果：" + result);
                    EntityUtils.consume(entity);
                    return result;
                }
            } finally {
                response.close();
            }
        } catch (Exception e) {
            log.error("发送失败",e);
        } finally {
            // 关闭连接,释放资源
            try {
                if(httpclient!=null) {
                    httpclient.close();
                }
            } catch (IOException e) {
                log.warn("关闭 HTTP 客户端失败: url={}", url, e);
            }
        }
        return "";
    }

    /**
     * 发送 post请求访问本地应用并根据传递参数不同返回不同结果
     *
     * @param url
     * @param params
     * @return
     */
    public static String postJson(String url, JSONObject params) {
        return postJson(url, params, null);
    }

    /**
     * 发送 post请求访问本地应用并根据传递参数不同返回不同结果
     *
     * @param url
     * @param params
     * @param headers
     * @return
     */
    public static String postJson(String url, JSONObject params,Map<String,String> headers) {
        // 创建默认的httpClient实例.
        CloseableHttpClient httpclient = null;
        try {
            httpclient = getHttpClient(url);
            // 创建httppost
            HttpPost httppost = new HttpPost(url);
            httppost.setHeader("content-Type", "application/json;charset=UTF-8");
            if(params!=null) {
                StringEntity se = new StringEntity(params.toString(), "UTF-8");
                se.setContentType("text/json");
                httppost.setEntity(se);
            }
            if(headers!=null && !headers.isEmpty()){
                for(String key : headers.keySet()){
                    String value = headers.get(key);
                    httppost.setHeader(key, value);
                }
            }
            log.debug("请求地址："+ url);
            CloseableHttpResponse response = httpclient.execute(httppost);
            try {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    String result = EntityUtils.toString(entity, "UTF-8");
                    log.debug("返回结果：" + result);
                    EntityUtils.consume(entity);
                    return result;
                }
            } finally {
                response.close();
            }
        } catch (Exception e) {
            log.error("发送失败",e);
        } finally {
            // 关闭连接,释放资源
            try {
                if(httpclient!=null) {
                    httpclient.close();
                }
            } catch (IOException e) {
                log.warn("关闭 HTTP 客户端失败: url={}", url, e);
            }
        }
        return "";
    }

    /**
     * 上传文件
     *
     * @param url
     * @param filename
     * @param params
     * @return
     */
    public static String upload(String url,String filename, Map<String,String> params) {
        CloseableHttpClient httpclient = null;
        try {
            httpclient = getHttpClient(url);
            HttpPost httppost = new HttpPost(url);

            FileBody file = new FileBody(new File(filename));

            MultipartEntityBuilder builder = MultipartEntityBuilder.create().addPart("file", file);
            if(params!=null && params.size()>0){
                for(String key : params.keySet()){
                    builder.addPart(key, new StringBody(params.get(key), ContentType.TEXT_PLAIN));
                }
            }
            HttpEntity reqEntity = builder.build();
            httppost.setEntity(reqEntity);

            CloseableHttpResponse response = httpclient.execute(httppost);
            try {
                HttpEntity entity = response.getEntity();
                if(entity!=null){
                    String result = EntityUtils.toString(entity, "UTF-8");
                    EntityUtils.consume(entity);
                    return result;
                }
            } finally {
                response.close();
            }
        } catch (Exception e) {
            log.error("发送失败",e);
        } finally {
            try {
                if(httpclient!=null) {
                    httpclient.close();
                }
            } catch (IOException e) {
                log.warn("关闭 HTTP 客户端失败: url={}", url, e);
            }
        }
        return "";
    }

    private static CloseableHttpClient getHttpClient(String url) throws Exception {
        try {
            if (url.startsWith("https://")) {
                return HttpClients.createDefault();
            }
            return HttpClients.custom().setSSLSocketFactory(sslFactory()).build();
        }catch (Exception ex){
            throw new Exception("构建httpclient失败");
        }
    }

    private static SSLContext sslContext() throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext sc = SSLContext.getInstance("SSL");
        sc.init(null, new TrustManager[]{new TrustAnyTrustManager()}, new java.security.SecureRandom());
        return sc;
    }

    private static SSLContext sslContext(String keystore,String password) throws KeyStoreException, FileNotFoundException, NoSuchAlgorithmException, KeyManagementException {
        KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
        FileInputStream instream = new FileInputStream(new File(keystore));
        try {
            // 加载keyStore d:\\tomcat.keystore
            trustStore.load(instream, password.toCharArray());
        } catch (CertificateException | IOException | NoSuchAlgorithmException e) {
            log.warn("加载 HTTPS 密钥库失败: keystore={}", keystore, e);
        } finally {
            try {
                instream.close();
            } catch (Exception ignore) {
            }
        }
        // 相信自己的CA和所有自签名的证书
        SSLContext sslcontext = SSLContexts.custom().loadTrustMaterial(trustStore, new TrustSelfSignedStrategy()).build();
        return sslcontext;
    }

    private static SSLConnectionSocketFactory sslFactory() throws KeyStoreException, FileNotFoundException, NoSuchAlgorithmException, KeyManagementException {
        SSLContext sc = sslContext();

        // 只允许使用TLSv1协议
        SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(sc, new String[] { "TLSv1" }, null,
                SSLConnectionSocketFactory.BROWSER_COMPATIBLE_HOSTNAME_VERIFIER);
        return sslsf;
    }

    public static void main(String[] args) throws Exception{

    }
}
