package com.soar.util;

import org.lionsoul.ip2region.DataBlock;
import org.lionsoul.ip2region.DbConfig;
import org.lionsoul.ip2region.DbMakerConfigException;
import org.lionsoul.ip2region.DbSearcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.ResourceUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Ip2Region 本地获取ip地址工具
 *
 * @author apple
 * @date 2022/03/23
 */
public class Ip2RegionUtil {
    private static final Logger log = LoggerFactory.getLogger(Ip2RegionUtil.class);
    private static final String PATH = "/ip2region.db";
    private static byte[] data;

    static {
        try {
            try (InputStream inputStream = new ClassPathResource(PATH).getInputStream()) {
                data = FileCopyUtils.copyToByteArray(inputStream);
            }
        } catch (Exception e) {
            log.warn("从类路径加载 ip2region 数据库失败，尝试回退到文件系统路径: {}", PATH, e);
            try {
                String filePath = ResourceUtils.getURL("classpath:").getPath() + PATH;
                filePath = filePath.substring(1);
                Path path = Paths.get(filePath);
                data = Files.readAllBytes(path);
            } catch (Exception e1) {
                log.error("加载 ip2region 数据库失败: {}", PATH, e1);
            }
        }
    }


    /**
     * 获取ip地址
     *
     * @param ip ipv4
     * @return 地址信息
     */
    public static IpInfo find(String ip) {
        try {
            DbConfig config = new DbConfig();
//            String dbFile = Ip2RegionUtil.class.getResource(PATH).getPath();
            DbSearcher searcher = new DbSearcher(config, data);

            //采用Btree搜索
            DataBlock block = searcher.memorySearch(ip);

            //打印位置信息（格式：国家|大区|省份|城市|运营商）
            String[] split = block.getRegion().split("\\|");
            IpInfo info = new IpInfo();


            info.setCountry(split[0]);
            info.setArea(split[1]);
            info.setProvince(split[2]);
            info.setCity(split[3]);
            info.setIsp(split[4]);

            return info;
        } catch (DbMakerConfigException | IOException e) {
            log.warn("根据 IP 查询归属地失败: ip={}", ip, e);
        }
        return null;
    }
}
