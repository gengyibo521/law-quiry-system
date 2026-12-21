package com.gengyibo.lawsystem.mapper;


import com.gengyibo.lawsystem.entity.AIEntity.LawyerDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 律师文档Mapper
 */
@Mapper
public interface LawyerDocumentMapper {
    /**
     * 插入文档记录
     */
    int insert(LawyerDocument document);

    /**
     * 根据律师ID查询文档列表
     */
    List<LawyerDocument> selectByLawyerId(@Param("lawyerId") String lawyerId);

    /**
     * 根据ID查询文档
     */
    LawyerDocument selectById(@Param("id") Long id);

    /**
     * 根据律师ID和文件名查询文档
     */
    LawyerDocument selectByLawyerIdAndFileName(@Param("lawyerId") String lawyerId, @Param("fileName") String fileName);

    /**
     * 逻辑删除文档
     */
    int deleteById(@Param("id") Long id);
}
