package com.gengyibo.lawsystem.service.impl;


import com.gengyibo.lawsystem.dto.lawerDto.GetAppliesByDTO;
import com.github.pagehelper.PageHelper;
import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.firstPage.UserConsultApplyDto;
import com.gengyibo.lawsystem.entity.firstPage.CaseImages;
import com.gengyibo.lawsystem.entity.humanEntity.UserConsultApply;
import com.gengyibo.lawsystem.mapper.UserConsultApplyMapper;
import com.gengyibo.lawsystem.mapper.firstPage.CaseImagesMapper;
import com.gengyibo.lawsystem.service.UserConsultApplyService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserConsultApplyServiceImpl implements UserConsultApplyService {

    @Autowired
    private UserConsultApplyMapper userConsultApplyMapper;

    @Autowired
    private CaseImagesMapper caseImagesMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Long> submitApply(UserConsultApplyDto apply) {
        try {
            // 设置默认值
            //先判断applyStatus是否为空
            if (apply.getApplyStatus() == null) {
                apply.setApplyStatus(1); // 默认状态为"已接受"
            }
            // 先判断isPublicHelp是否为空
            if (apply.getIsPublicHelp() == null) {
                apply.setIsPublicHelp(0); // 默认不是公共咨询
            }
            apply.setApplyTime(LocalDateTime.now());
            apply.setCreateTime(LocalDateTime.now());
            apply.setUpdateTime(LocalDateTime.now());
            // 转换为UserConsultApply实体类
            UserConsultApply userConsultApply = new UserConsultApply();
            BeanUtils.copyProperties(apply, userConsultApply);
            int rows = userConsultApplyMapper.insert(userConsultApply);
            // 处理图片
            if(apply.getImages() != null && !apply.getImages().isEmpty()){
                // 插入图片记录
                apply.getImages().forEach(image -> {
                    CaseImages caseImages = new CaseImages();
                    caseImages.setBizType("help");
                    caseImages.setLegalHelpId(userConsultApply.getId());
                    caseImages.setImageUrl(image.getImageUrl());
                    caseImages.setSort(image.getSort());
                    caseImages.setImageName(image.getImageName());
                    caseImages.setCreateTime(LocalDateTime.now());
                    caseImagesMapper.insert(caseImages);
                });
            }
            if (rows > 0) {
                return Result.success(apply.getId());
            } else {
                return Result.error("提交失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("提交咨询申请失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<UserConsultApplyDto> getApplyDetail(Long id) {
        try {
            UserConsultApply apply = userConsultApplyMapper.selectById(id);
            if (apply == null) {
                return Result.error(404, "咨询申请不存在");
            }
            // 转换为UserConsultApplyDto
            UserConsultApplyDto dto = new UserConsultApplyDto();
            BeanUtils.copyProperties(apply, dto);
            // 处理图片
            List<CaseImages> images = caseImagesMapper.selectByLegalHelpId(apply.getId());
            dto.setImages(images);
            return Result.success(dto);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询咨询申请详情失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<java.util.List<UserConsultApplyDto>> getAppliesByUserId(Long userId,Boolean isPublic) {
        try {
            List<UserConsultApply> applies = null;
            if (isPublic){
                //如果查询的是公共的，只允许查询public
                applies = userConsultApplyMapper.selectByUserId(userId);
            }else {
                //查询全部，但只可以查询自己的咨询申请
                applies = userConsultApplyMapper.selectAllApplies(userId);
            }
            // 转换为UserConsultApplyDto列表
            List<UserConsultApplyDto> dtos = applies.stream()
                    .map(apply -> {
                        UserConsultApplyDto dto = new UserConsultApplyDto();
                        BeanUtils.copyProperties(apply, dto);
                        // 处理图片
                        List<CaseImages> images = caseImagesMapper.selectByLegalHelpId(apply.getId());
                        dto.setImages(images);
                        return dto;
                    })
                    .collect(Collectors.toList());
            return Result.success(dtos);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询用户咨询申请列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<java.util.List<UserConsultApplyDto>> getAppliesByDto(GetAppliesByDTO getAppliesByDTO) {
        try {
            // 注意：这里实际返回的是 List<UserConsultApply>，需要转换为 List<UserConsultApplyDto>
            List<UserConsultApply> applies = userConsultApplyMapper.selectByDto(getAppliesByDTO);
            // 转换为 UserConsultApplyDto 列表
            List<UserConsultApplyDto> dtos = applies.stream()
                    .map(apply -> {
                        UserConsultApplyDto dto = new UserConsultApplyDto();
                        BeanUtils.copyProperties(apply, dto);
                        // 处理图片
                        List<CaseImages> images = caseImagesMapper.selectByLegalHelpId(apply.getId());
                        dto.setImages(images);
                        return dto;
                    })
                    .collect(Collectors.toList());
            //返回结果
            return Result.success(dtos);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询律师咨询申请列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> respondApply(Long id, String responseContent) {
        try {
            UserConsultApply apply = userConsultApplyMapper.selectById(id);
            if (apply == null) {
                return Result.error(404, "咨询申请不存在");
            }

            // 更新回复内容和时间
            apply.setResponseContent(responseContent);
            apply.setResponseTime(LocalDateTime.now());
            apply.setUpdateTime(LocalDateTime.now());

            int rows = userConsultApplyMapper.update(apply);
            if (rows > 0) {
                return Result.success(null);
            } else {
                return Result.error("回复更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("回复咨询申请失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateResolvedStatus(Long id, Integer isResolved) {
        try {
            UserConsultApply apply = userConsultApplyMapper.selectById(id);
            if (apply == null) {
                return Result.error(404, "咨询申请不存在");
            }

            apply.setIsResolved(isResolved);
            apply.setUpdateTime(LocalDateTime.now());

            int rows = userConsultApplyMapper.update(apply);
            if (rows > 0) {
                return Result.success(null);
            } else {
                return Result.error("状态更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新解决状态失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<List<UserConsultApplyDto>> getPublicApplies(Integer pageNum, Integer pageSize) {
        try {
            // 使用PageHelper进行分页
            PageHelper.startPage(pageNum, pageSize);
            
            List<UserConsultApply> applies = userConsultApplyMapper.selectPublicApplies();
            // 转换为DTO
            List<UserConsultApplyDto> dtoList = applies.stream().map(apply -> {
                UserConsultApplyDto dto = new UserConsultApplyDto();
                dto.setId(apply.getId());
                dto.setUserId(apply.getUserId());
                dto.setLawyerId(apply.getLawyerId());
                dto.setConsultType(apply.getConsultType());
                dto.setTitle(apply.getTitle());
                dto.setDescription(apply.getDescription());
                dto.setApplyTime(apply.getApplyTime());
                dto.setApplyStatus(apply.getApplyStatus());
                dto.setApplyStatusText(apply.getApplyStatusText());
                dto.setResponseContent(apply.getResponseContent());
                dto.setResponseTime(apply.getResponseTime());
                dto.setIsResolved(apply.getIsResolved());
                dto.setCreateTime(apply.getCreateTime());
                dto.setUpdateTime(apply.getUpdateTime());
                dto.setLawyerUserId(apply.getLawyerUserId());
                dto.setIsPublicHelp(apply.getIsPublicHelp());
                // 查询图片列表
                List<CaseImages> images = caseImagesMapper.selectByLegalHelpId(apply.getId());
                dto.setImages(images);
                return dto;
            }).collect(Collectors.toList());
            return Result.success(dtoList);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询公共咨询申请列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateApply(UserConsultApplyDto apply) {
        try {
            UserConsultApply existingApply = userConsultApplyMapper.selectById(apply.getId());
            if (existingApply == null) {
                return Result.error(404, "咨询申请不存在");
            }
            UserConsultApply userConsultApply = new UserConsultApply();
            BeanUtils.copyProperties(apply, userConsultApply);
            int rows = userConsultApplyMapper.update(userConsultApply);
            if (rows > 0 && apply.getImages() != null && !apply.getImages().isEmpty()) {
                // 处理图片更新
                // 先删除原有的图片
                caseImagesMapper.deleteByLegalHelpId(apply.getId());
                // 再插入新的图片
                if (apply.getImages() != null && !apply.getImages().isEmpty()) {
                    for (CaseImages image : apply.getImages()) {
                        image.setBizType("help");
                        image.setLawyerCasesId(null);
                        image.setLegalHelpId(apply.getId());
                        image.setCreateTime(LocalDateTime.now());
                        caseImagesMapper.insert(image);
                    }
                }
                return Result.success(null);
            }
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("修改咨询申请失败：" + e.getMessage());
        }

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteApply(Long id) {
        try {
            UserConsultApply existingApply = userConsultApplyMapper.selectById(id);
            if (existingApply == null) {
                return Result.error(404, "咨询申请不存在");
            }
            //判断咨询是否是待接单状态
            if (existingApply.getApplyStatus() != 3) {
                return Result.error(400, "咨询申请状态不是待接单状态，不能删除");
            }
            //是待接单状态，可以删除
            // 先删除关联的图片
            caseImagesMapper.deleteByLegalHelpId(id);
            
            // 再删除咨询申请本身
            int rows = userConsultApplyMapper.deleteById(id);
            if (rows > 0) {
                return Result.success(null);
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除咨询申请失败：" + e.getMessage());
        }
    }

    /**
     * 拒绝律师
     * @param apply
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> rejectApply(UserConsultApplyDto apply) {
        //1,查询咨询申请是否存在
        UserConsultApply existingApply = userConsultApplyMapper.selectById(apply.getId());
        if (existingApply == null) {
            return Result.error(404, "咨询申请不存在");
        }
        //2,判断咨询申请是否是接受状态
        if (existingApply.getApplyStatus() != 1) {
            return Result.error(400, "咨询申请状态不是接受状态，不能拒绝律师");
        }
        //3，先修改咨询申请状态为待接单状态，且律师ID设为空，回复内容设为空，回复时间设为空，问题解决状态设为0
        UserConsultApply userConsultApply = new UserConsultApply();
        BeanUtils.copyProperties(apply, userConsultApply);
        userConsultApply.setLawyerId(null);
        userConsultApply.setApplyStatus(3);
        userConsultApply.setResponseContent(null);
        userConsultApply.setResponseTime(null);
        userConsultApply.setIsResolved(0);
        userConsultApply.setLawyerUserId(null);
        userConsultApply.setUpdateTime(LocalDateTime.now());
        int rows = userConsultApplyMapper.updateReject(userConsultApply);
        if (rows > 0) {
            //4，新生成一个拒绝的记录
            UserConsultApply rejectApply = new UserConsultApply();
            BeanUtils.copyProperties(apply, rejectApply);
            rejectApply.setApplyStatus(2);
            rejectApply.setIsPublicHelp(0);
            //新增拒绝的记录
            userConsultApplyMapper.insert(rejectApply);
            //同时，新增的拒绝记录，对应的图片也新增
            if (apply.getImages() != null && !apply.getImages().isEmpty()) {
                for (CaseImages image : apply.getImages()) {
                    image.setBizType("help");
                    image.setLawyerCasesId(null);
                    image.setLegalHelpId(rejectApply.getId());
                    image.setCreateTime(LocalDateTime.now());
                    caseImagesMapper.insert(image);
                }
            }
        }
        return Result.success("拒绝律师成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> cancelApply(Long id) {
        //1,查询咨询申请是否存在
        UserConsultApply existingApply = userConsultApplyMapper.selectById(id);
        if (existingApply == null) {
            return Result.error(404, "咨询申请不存在");
        }
        //2,判断咨询申请是否是待接单状态
        if (existingApply.getApplyStatus() != 1) {
            return Result.error(400, "咨询申请状态不是已接受状态，不能取消");
        }
        //3,取消咨询申请，将applyStatus设为4
        UserConsultApply userConsultApply = new UserConsultApply();
        userConsultApply.setId(id);
        userConsultApply.setApplyStatus(4);
        userConsultApply.setUpdateTime(LocalDateTime.now());
        int rows = userConsultApplyMapper.update(userConsultApply);
        if (rows > 0) {
            return Result.success("取消咨询申请成功");
        } else {
            return Result.error("取消咨询申请失败");
        }
    }

    /**
     * 根据律师ID查询咨询申请列表
     */
    @Override
    public Result<List<UserConsultApplyDto>> getAppliesByLawyerId(Integer lawyerId) {
        try {
            // 注意：这里实际返回的是 List<UserConsultApply>，需要转换为 List<UserConsultApplyDto>
            List<UserConsultApply> applies = userConsultApplyMapper.selectByLawyerId(lawyerId);
            // 转换为 UserConsultApplyDto 列表
            List<UserConsultApplyDto> dtos = applies.stream()
                    .map(apply -> {
                        UserConsultApplyDto dto = new UserConsultApplyDto();
                        BeanUtils.copyProperties(apply, dto);
                        // 处理图片
                        List<CaseImages> images = caseImagesMapper.selectByLegalHelpId(apply.getId());
                        dto.setImages(images);
                        return dto;
                    })
                    .collect(Collectors.toList());
            //返回结果
            return Result.success(dtos);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询律师咨询申请列表失败：" + e.getMessage());
        }
    }
}
