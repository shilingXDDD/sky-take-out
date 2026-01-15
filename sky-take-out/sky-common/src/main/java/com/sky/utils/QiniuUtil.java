package com.sky.utils;

import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import com.sky.properties.JwtProperties;
import com.sky.properties.QiniuProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

@Slf4j
@Component
public class QiniuUtil {

    @Autowired
    private QiniuProperties qiniuProperties;

    /**
     * 文件上传
     *
     * @param bytes      文件字节数组
     * @param objectName 上传到七牛云的文件名
     * @return 上传后的文件访问URL
     */
    public String upload(byte[] bytes, String objectName) {
        // 创建配置对象，指定存储区域
        Configuration cfg = new Configuration(Region.huabei()); // 根据实际区域选择

        // 创建上传管理器
        UploadManager uploadManager = new UploadManager(cfg);

        try {
            // 生成上传凭证
            Auth auth = Auth.create(qiniuProperties.getAccessKey(), qiniuProperties.getSecretKey());
            String upToken = auth.uploadToken(qiniuProperties.getBucketName());

            // 上传文件
            Response response = uploadManager.put(
                    new ByteArrayInputStream(bytes),
                    objectName,
                    upToken,
                    null,
                    null
            );

            // 解析上传成功的结果
            if (response.isOK() && response.isJson()) {
                log.info("文件上传成功: {}", response.bodyString());
            } else {
                log.error("文件上传失败: {}", response.bodyString());
                throw new RuntimeException("文件上传失败: " + response.statusCode);
            }
        } catch (QiniuException ex) {
            Response r = ex.response;
            log.error("七牛云上传异常: {}", r.toString());
            try {
                log.error("异常详情: {}", r.bodyString());
            } catch (QiniuException ex2) {
                // 忽略读取异常详情时的错误
            }
            throw new RuntimeException("文件上传失败", ex);
        }

        // 构建并返回文件访问URL
        // 构建并返回文件访问URL
        StringBuilder url = new StringBuilder();
        // 假设这里使用http协议，你可以根据实际情况改成https
        url.append("http://");
        url.append(qiniuProperties.getDomain());
        if (!qiniuProperties.getDomain().endsWith("/")) {
            url.append("/");
        }
        url.append(objectName);

        String fileUrl = url.toString();
        log.info("文件上传到: {}", fileUrl);
        return fileUrl;
    }
}
