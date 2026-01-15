package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@ConfigurationProperties(prefix = "sky.qiniu")
@Data
@Component
public class QiniuProperties {
    private String accessKey;       // 七牛云AccessKey
    private String secretKey;       // 七牛云SecretKey
    private String bucketName;      // 存储空间名称
    private String domain;          // 访问域名(如: http://xxx.clouddn.com)

}
