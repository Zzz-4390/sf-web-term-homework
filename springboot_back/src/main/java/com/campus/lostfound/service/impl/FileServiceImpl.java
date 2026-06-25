package com.campus.lostfound.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * 文件上传服务实现类
 */
@Service
public class FileServiceImpl implements FileService {

    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024L;

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    @Value("${aliyun.oss.access-key-id:}")
    private String accessKeyId;

    @Value("${aliyun.oss.access-key-secret:}")
    private String accessKeySecret;

    @Value("${aliyun.oss.dir-prefix:campus-lost-found}")
    private String dirPrefix;

    @Value("${aliyun.oss.url-prefix:}")
    private String urlPrefix;

    private OSS ossClient;

    @PostConstruct
    public void init() {
        if (isBlank(accessKeyId) || isBlank(accessKeySecret)) {
            return;
        }
        this.ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
    }

    @PreDestroy
    public void destroy() {
        if (this.ossClient != null) {
            this.ossClient.shutdown();
        }
    }

    @Override
    public String uploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        if (this.ossClient == null) {
            throw new BusinessException("OSS未配置AccessKey，请设置环境变量 ALIYUN_OSS_ACCESS_KEY_ID 和 ALIYUN_OSS_ACCESS_KEY_SECRET");
        }
        validateImage(file);

        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename, file.getContentType());

        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectName = normalizePrefix(dirPrefix) + "/images/" + dateDir + "/"
                + UUID.randomUUID().toString().replace("-", "") + extension;

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        metadata.setContentType(file.getContentType());

        try (InputStream inputStream = file.getInputStream()) {
            ossClient.putObject(bucketName, objectName, inputStream, metadata);
            ossClient.setObjectAcl(bucketName, objectName, CannedAccessControlList.PublicRead);
            return buildFileUrl(objectName);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            throw new BusinessException("OSS上传失败：" + e.getMessage());
        }
    }

    private void validateImage(MultipartFile file) {
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException("图片大小不能超过10MB");
        }

        String contentType = file.getContentType();
        if (!"image/jpeg".equals(contentType)
                && !"image/png".equals(contentType)
                && !"image/webp".equals(contentType)
                && !"image/gif".equals(contentType)) {
            throw new BusinessException("仅支持JPG、PNG、WEBP、GIF格式图片");
        }
    }

    private String getExtension(String originalFilename, String contentType) {
        if (originalFilename != null && originalFilename.contains(".")) {
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase(Locale.ROOT);
            if (extension.matches("\\.(jpg|jpeg|png|webp|gif)")) {
                return extension;
            }
        }

        if ("image/png".equals(contentType)) {
            return ".png";
        }
        if ("image/webp".equals(contentType)) {
            return ".webp";
        }
        if ("image/gif".equals(contentType)) {
            return ".gif";
        }
        return ".jpg";
    }

    private String buildFileUrl(String objectName) {
        String prefix = isBlank(urlPrefix)
                ? "https://" + bucketName + "." + endpoint.replaceFirst("^https?://", "")
                : urlPrefix;
        return stripTrailingSlash(prefix) + "/" + objectName;
    }

    private String normalizePrefix(String value) {
        if (isBlank(value)) {
            return "campus-lost-found";
        }
        return stripTrailingSlash(value.replaceFirst("^/+", ""));
    }

    private String stripTrailingSlash(String value) {
        return value.replaceFirst("/+$", "");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
