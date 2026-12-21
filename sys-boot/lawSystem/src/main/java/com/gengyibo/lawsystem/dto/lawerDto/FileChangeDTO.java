package com.gengyibo.lawsystem.dto.lawerDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件变化信息 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileChangeDTO {
    /**
     * 文件名
     */
    private String filename;
    
    /**
     * 文件绝对路径
     */
    private String absolutePath;
    
    /**
     * 变化类型：CREATE(新增), DELETE(删除), MODIFY(修改)
     */
    private ChangeType changeType;
    
    /**
     * 变化类型枚举
     */
    public enum ChangeType {
        CREATE,   // 新增
        DELETE,   // 删除
        MODIFY    // 修改
    }
}
