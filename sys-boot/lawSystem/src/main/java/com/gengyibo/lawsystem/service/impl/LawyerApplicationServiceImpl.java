package com.gengyibo.lawsystem.service.impl;

import com.gengyibo.lawsystem.common.Result;

import com.gengyibo.lawsystem.dto.application.LawyerApplicationCreateDTO;
import com.gengyibo.lawsystem.dto.application.LawyerApplicationRecordDTO;
import com.gengyibo.lawsystem.dto.user.UpdateUserDTO;
import com.gengyibo.lawsystem.entity.Application.LawyerApplication;
import com.gengyibo.lawsystem.entity.Application.LawyerApplicationExperience;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerExperience;
import com.gengyibo.lawsystem.mapper.LawyerDetailMapper;
import com.gengyibo.lawsystem.mapper.LawyerExperienceMapper;
import com.gengyibo.lawsystem.mapper.UserMapper;
import com.gengyibo.lawsystem.mapper.application.LawyerApplicationExperienceMapper;
import com.gengyibo.lawsystem.mapper.application.LawyerApplicationMapper;
import com.gengyibo.lawsystem.service.LawyerApplicationService;
import com.gengyibo.lawsystem.service.UserService;
import com.gengyibo.lawsystem.utils.GengerateInfoUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LawyerApplicationServiceImpl implements LawyerApplicationService {
    
    @Autowired
    private LawyerApplicationMapper lawyerApplicationMapper;
    
    @Autowired
    private LawyerApplicationExperienceMapper lawyerApplicationExperienceMapper;
    
    @Autowired
    private LawyerDetailMapper lawyerDetailMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private LawyerExperienceMapper lawyerExperienceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Long> submitApplication(LawyerApplicationCreateDTO createDTO) {
        try {
            if (createDTO.getUserId() == null) {
                return Result.error(400, "用户 ID 不能为空");
            }
            
            LawyerApplication existApp = lawyerApplicationMapper.selectByUserIdAndStatus(createDTO.getUserId(), 0);
            if (existApp != null) {
                return Result.error(409, "您有待审核的申请，无法重复提交");
            }
            
            LawyerApplication application = new LawyerApplication();
            BeanUtils.copyProperties(createDTO, application);
            application.setStatus(0);
            application.setSubmitTime(LocalDateTime.now());
            application.setCreateTime(LocalDateTime.now());
            application.setUpdateTime(LocalDateTime.now());
            
            int rows = lawyerApplicationMapper.insert(application);
            if (rows <= 0) {
                return Result.error("提交申请失败");
            }
            
            if (createDTO.getExperiences() != null && !createDTO.getExperiences().isEmpty()) {
                List<LawyerApplicationExperience> experiences = new ArrayList<>();
                for (LawyerApplicationCreateDTO.ExperienceDTO expDTO : createDTO.getExperiences()) {
                    LawyerApplicationExperience experience = new LawyerApplicationExperience();
                    experience.setApplicationId(application.getId());
                    experience.setStartTime(expDTO.getStartTime());
                    experience.setEndTime(expDTO.getEndTime());
                    experience.setExperienceContent(expDTO.getExperienceContent());
                    experience.setCreateTime(LocalDateTime.now());
                    experiences.add(experience);
                }
                lawyerApplicationExperienceMapper.insertBatch(experiences);
            }
            
            return Result.success(application.getId());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("提交申请失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<LawyerApplicationRecordDTO>> getApplicationRecords(Long userId) {
        try {
            if (userId == null) {
                return Result.error(400, "用户 ID 不能为空");
            }
            
            List<LawyerApplication> applications = lawyerApplicationMapper.selectByUserId(userId);
            List<LawyerApplicationRecordDTO> records = new ArrayList<>();
            
            if (applications != null) {
                for (LawyerApplication app : applications) {
                    LawyerApplicationRecordDTO record = new LawyerApplicationRecordDTO();
                    record.setId(app.getId());
                    record.setLawyerName(app.getLawyerName());
                    record.setLawFirm(app.getLawFirm());
                    record.setPracticeYear(app.getPracticeYear());
                    record.setExpertise(app.getExpertise());
                    record.setStatus(app.getStatus());
                    record.setCreateTime(app.getCreateTime());
                    record.setRejectReason(app.getRejectReason());
                    records.add(record);
                }
            }
            
            return Result.success(records);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询申请记录失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<LawyerApplication> getApplicationDetail(Long applicationId) {
        try {
            if (applicationId == null) {
                return Result.error(400, "申请 ID 不能为空");
            }
            
            LawyerApplication application = lawyerApplicationMapper.selectById(applicationId);
            if (application == null) {
                return Result.error(404, "申请信息不存在");
            }
            
            List<LawyerApplicationExperience> experiences = lawyerApplicationExperienceMapper.selectByApplicationId(applicationId);
            application.setExperiences(experiences);
            
            return Result.success(application);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询申请详情失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> editApplication(LawyerApplicationCreateDTO createDTO) {
        try {
            if (createDTO.getUserId() == null) {
                return Result.error(400, "用户 ID 不能为空");
            }
            
            LawyerApplication existApp = lawyerApplicationMapper.selectByUserIdAndStatus(createDTO.getUserId(), 0);
            if (existApp != null) {
                return Result.error(409, "您有待审核的申请，无法修改");
            }
            // ✅ 先查询用户被驳回的申请记录
            List<LawyerApplication> rejectedApps = lawyerApplicationMapper.selectByUserId(createDTO.getUserId());
            LawyerApplication rejectedApp = null;
            for (LawyerApplication app : rejectedApps) {
                if (app.getStatus() == 2) {
                    rejectedApp = app;
                    break;
                }
            }

            if (rejectedApp == null) {
                return Result.error(404, "未找到可修改的被驳回申请");
            }

            // ✅ 使用被驳回申请的 ID 进行更新
            LawyerApplication application = new LawyerApplication();
            BeanUtils.copyProperties(createDTO, application);
            application.setId(rejectedApp.getId()); // ✅ 设置 ID
            application.setStatus(0); // 重置为待审核状态
            application.setSubmitTime(LocalDateTime.now());
            application.setUpdateTime(LocalDateTime.now());

            int rows = lawyerApplicationMapper.update(application);
            if (rows <= 0) {
                return Result.error("修改申请失败");
            }
            
            lawyerApplicationExperienceMapper.deleteByApplicationId(application.getId());
            
            if (createDTO.getExperiences() != null && !createDTO.getExperiences().isEmpty()) {
                List<LawyerApplicationExperience> experiences = new ArrayList<>();
                for (LawyerApplicationCreateDTO.ExperienceDTO expDTO : createDTO.getExperiences()) {
                    LawyerApplicationExperience experience = new LawyerApplicationExperience();
                    experience.setApplicationId(application.getId());
                    experience.setStartTime(expDTO.getStartTime());
                    experience.setEndTime(expDTO.getEndTime());
                    experience.setExperienceContent(expDTO.getExperienceContent());
                    experience.setCreateTime(LocalDateTime.now());
                    experiences.add(experience);
                }
                lawyerApplicationExperienceMapper.insertBatch(experiences);
            }
            
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("修改申请失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> acceptLawyerQualification(Long userId) {
        try {
            if (userId == null) {
                return Result.error(400, "用户 ID 不能为空");
            }

            // 1. 查询该用户的已通过申请
            LawyerApplication application = lawyerApplicationMapper.selectByUserIdAndStatus(userId, 1);
            if (application == null) {
                return Result.error(404, "未找到已通过的律师资格申请");
            }

            // 2. 将申请状态更新为"已接受"（status=3）
            application.setStatus(3);
            application.setAuditTime(LocalDateTime.now());
            application.setUpdateTime(LocalDateTime.now());
            int updateRows = lawyerApplicationMapper.update(application);
            if (updateRows <= 0) {
                return Result.error("更新申请状态失败");
            }

            // 3. 将申请信息迁移到 lawyer_detail 表
            LawyerDetail lawyerDetail = new LawyerDetail();
            BeanUtils.copyProperties(application, lawyerDetail);
            lawyerDetail.setId(null); // 清空 ID，让数据库自增

            int insertRows = lawyerDetailMapper.insert(lawyerDetail);
            if (insertRows <= 0) {
                throw new RuntimeException("插入律师详情失败");
            }

            // 获取新生成的律师 ID
            Integer lawyerId = lawyerDetail.getId();
            if (lawyerId == null) {
                // 如果插入后 ID 未回填，查询身份证号获取
                LawyerDetail queryLawyer = lawyerDetailMapper.selectByIdCard(application.getLawyerIdCard());
                if (queryLawyer != null) {
                    lawyerId = queryLawyer.getId();
                } else {
                    throw new RuntimeException("获取律师 ID 失败");
                }
            }

            // 4. 将申请经历迁移到 lawyer_experience 表
            List<LawyerApplicationExperience> appExperiences = lawyerApplicationExperienceMapper.selectByApplicationId(application.getId());
            if (appExperiences != null && !appExperiences.isEmpty()) {
                for (LawyerApplicationExperience appExp : appExperiences) {
                    LawyerExperience experience = new LawyerExperience();
                    experience.setLawyerId(lawyerId);
                    experience.setStartTime(appExp.getStartTime());
                    experience.setEndTime(appExp.getEndTime());
                    experience.setExperienceContent(appExp.getExperienceContent());

                    int expRows = lawyerExperienceMapper.insert(experience);
                    if (expRows <= 0) {
                        throw new RuntimeException("插入律师经历失败");
                    }
                }
            }

            // 5. 更新 sys_user_info 表的 is_lawyer 字段为 1,还有lawyer_id字段
            UpdateUserDTO updateUserDTO = new UpdateUserDTO();
            updateUserDTO.setId(userId);
            updateUserDTO.setIsLawyer(1);
            updateUserDTO.setLawyerId(lawyerId.longValue());
            int userUpdateRows = userMapper.updateUserInfo(updateUserDTO);
            if (userUpdateRows <= 0) {
                throw new RuntimeException("更新用户律师身份失败");
            }

            //
            //先查询完整的律师详情
            lawyerDetail = userService.getLawyerById(lawyerId);
            GengerateInfoUtil.generateInfo(lawyerDetail);

            return Result.success("律师资格已接受，请重新登录");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("接受律师资格失败：" + e.getMessage());
        }
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> cancelApplication(Long userId) {
        try {
            if (userId == null) {
                return Result.error(400, "用户 ID 不能为空");
            }

            // 1. 查询该用户的待审核或已通过的申请
            LawyerApplication application = lawyerApplicationMapper.selectByUserIdAndStatus(userId, 0);
            if (application == null) {
                // 尝试查询已通过的申请
                application = lawyerApplicationMapper.selectByUserIdAndStatus(userId, 1);
            }

            if (application == null) {
                return Result.error(404, "未找到可取消的申请");
            }

            // 2. 检查申请状态是否允许取消（0-待审核 或 1-已通过）
            if (application.getStatus() != 0 && application.getStatus() != 1) {
                return Result.error(400, "当前申请状态不允许取消");
            }

            // 3. 将申请状态更新为"已取消"（status=4）
            application.setStatus(4);
            application.setUpdateTime(LocalDateTime.now());
            int updateRows = lawyerApplicationMapper.update(application);
            if (updateRows <= 0) {
                return Result.error("取消申请失败");
            }

            return Result.success("申请已取消");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("取消申请失败：" + e.getMessage());
        }
    }

}
