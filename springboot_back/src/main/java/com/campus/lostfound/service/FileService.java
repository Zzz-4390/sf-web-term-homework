package com.campus.lostfound.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务接口
 */
public interface FileService {

    /**
     * 文件上传
     *
     * @param file 上传的文件
     * @return 访问URL
     */
    String uploadFile(MultipartFile file);
}
