package com.gengyibo.lawsystem.controller.lawyer;


import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.entity.AIEntity.LawyerDocument;
import com.gengyibo.lawsystem.service.LawyerDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 律师文档控制器
 */
@RestController
@RequestMapping("/api/v1/lawyer/document")
@Tag(name = "律师文档管理", description = "律师文档上传、查询、删除接口")
public class LawyerDocumentController {

    @Autowired
    private LawyerDocumentService lawyerDocumentService;

    /**
     * 上传文档
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文档", description = "律师上传知识文档")
    public Result uploadDocument(
            @Parameter(description = "律师ID", required = true) @RequestParam("lawyerId") String lawyerId,
            @Parameter(description = "文档文件", required = true) @RequestParam("file") MultipartFile file) {
        try {
            lawyerDocumentService.uploadDocument(lawyerId, file);
            return Result.success("文档上传成功");
        } catch (IOException e) {
            return Result.error("文档上传失败：" + e.getMessage());
        }
    }

    /**
     * 查询律师的文档列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询文档列表", description = "查询律师已上传的文档列表")
    public Result<List<LawyerDocument>> getDocuments(
            @Parameter(description = "律师ID", required = true) @RequestParam("lawyerId") String lawyerId) {
        List<LawyerDocument> documents = lawyerDocumentService.getDocumentsByLawyerId(lawyerId);
        return Result.success(documents);
    }

    /**
     * 删除文档
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除文档", description = "删除律师已上传的文档")
    public Result deleteDocument(
            @Parameter(description = "文档ID", required = true) @PathVariable("id") Long id) {
        try {
            lawyerDocumentService.deleteDocument(id);
            return Result.success("文档删除成功");
        } catch (Exception e) {
            return Result.error("文档删除失败：" + e.getMessage());
        }
    }
}
