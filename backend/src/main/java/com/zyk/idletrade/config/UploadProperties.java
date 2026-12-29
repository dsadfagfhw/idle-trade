package com.zyk.idletrade.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 本地上传目录配置（图片存本地文件系统；生产可换 S3/MinIO）
 */
@Data
@Component
@ConfigurationProperties(prefix = "idletrade.upload")
public class UploadProperties {

    private String dir = "./uploads";
}
