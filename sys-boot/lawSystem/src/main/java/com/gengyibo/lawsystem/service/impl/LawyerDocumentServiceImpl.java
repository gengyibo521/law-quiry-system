package com.gengyibo.lawsystem.service.impl;


import com.gengyibo.lawsystem.AiService.VectorUpdateService;
import com.gengyibo.lawsystem.entity.AIEntity.LawyerDocument;
import com.gengyibo.lawsystem.mapper.LawyerDocumentMapper;
import com.gengyibo.lawsystem.service.LawyerDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 律师文档服务实现类
 */
@Service
public class LawyerDocumentServiceImpl implements LawyerDocumentService {

    @Autowired
    private LawyerDocumentMapper lawyerDocumentMapper;

    @Autowired
    private VectorUpdateService vectorUpdateService;

    // 文档存储路径 - 使用相对路径，基于当前项目目录
    private static final String DOCUMENT_STORAGE_PATH = System.getProperty("user.dir") + "\\lawSystem\\src\\main\\resources\\static\\"; // 确保目录存在

    @Override
    @Transactional
    public void uploadDocument(String lawyerId, MultipartFile file) throws IOException {
        // 1. 确保存储目录存在
        File storageDir = new File(DOCUMENT_STORAGE_PATH);
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }

        // 2. 保存文件到本地
        String fileName = file.getOriginalFilename();
        String filePath = DOCUMENT_STORAGE_PATH + fileName;
        File dest = new File(filePath);
        file.transferTo(dest);

        // 3. 保存文档信息到数据库
        LawyerDocument document = new LawyerDocument();
        document.setLawyerId(lawyerId);
        document.setFileName(fileName);
        document.setFilePath(filePath);
        document.setFileSize(file.getSize());
        document.setContentType(file.getContentType());
        document.setIsDeleted(0);
        lawyerDocumentMapper.insert(document);

        //开启独立线程更新向量库
        new Thread(() -> {
            try {
                vectorUpdateService.updateFileVector(lawyerId, fileName, filePath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
        //线程执行完，自动关闭
    }

    @Override
    public List<LawyerDocument> getDocumentsByLawyerId(String lawyerId) {
        return lawyerDocumentMapper.selectByLawyerId(lawyerId);
    }

    @Override
    @Transactional
    public void deleteDocument(Long id) {
        // 1. 获取文档信息
        LawyerDocument document = lawyerDocumentMapper.selectById(id);
        if (document != null) {
            // 2. 从向量库中删除
            new Thread(() -> {
                vectorUpdateService.deleteVector(document.getLawyerId(), document.getFileName());
            }).start();
            //线程执行完，自动关闭

            // 3. 从数据库中删除（逻辑删除）
            lawyerDocumentMapper.deleteById(id);

            // 4. 删除本地文件
            File file = new File(document.getFilePath());
            if (file.exists()) {
                file.delete();
            }
        }
    }

    @Override
    public LawyerDocument getDocumentById(Long id) {
        return lawyerDocumentMapper.selectById(id);
    }
}
