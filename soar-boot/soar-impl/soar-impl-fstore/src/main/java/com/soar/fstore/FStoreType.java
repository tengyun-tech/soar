package com.soar.fstore;

/**
 * 资源服务器类型枚举
 *
 * @author apple
 * @date 2022/03/23
 */
public enum FStoreType {
    /**
     * 默认没有
     */
    NONE,
    /**
     * 阿里oss存储
     */
    OSS,
    /**
     * minio 存储
     */
    MINIO,
    /**
     * disk 本地磁盘存储
     */
    DISK,
}
