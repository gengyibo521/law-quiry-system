package com.gengyibo.lawsystem.service;


import com.gengyibo.lawsystem.entity.AIEntity.LawyerDocument;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 律师文档服务接口
 */
public interface LawyerDocumentService {
    /**
     * 上传文档
     */
    void uploadDocument(String lawyerId, MultipartFile file) throws IOException;

    /**
     * 查询律师的文档列表
     */
    List<LawyerDocument> getDocumentsByLawyerId(String lawyerId);

    /**
     * 删除文档
     */
    void deleteDocument(Long id);

    /**
     * 根据ID获取文档
     */
    LawyerDocument getDocumentById(Long id);
}
