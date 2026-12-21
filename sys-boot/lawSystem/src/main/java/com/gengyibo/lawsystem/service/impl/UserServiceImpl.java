package com.gengyibo.lawsystem.service.impl;

import com.gengyibo.lawsystem.dto.lawerDto.GetAppliesByDTO;
import com.gengyibo.lawsystem.dto.regist.RegisterDTO;
import com.gengyibo.lawsystem.dto.user.UpdateUserDTO;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerExperience;
import com.gengyibo.lawsystem.entity.humanEntity.LoginInfo;
import com.gengyibo.lawsystem.entity.humanEntity.SysUserInfo;
import com.gengyibo.lawsystem.mapper.LawyerDetailMapper;
import com.gengyibo.lawsystem.mapper.LawyerExperienceMapper;
import com.gengyibo.lawsystem.mapper.UserConsultApplyMapper;
import com.gengyibo.lawsystem.mapper.UserMapper;
import com.gengyibo.lawsystem.service.UserService;
import com.gengyibo.lawsystem.utils.JwtUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private LawyerDetailMapper lawyerDetailMapper;
    @Autowired
    private LawyerExperienceMapper lawyerExperienceMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserConsultApplyMapper userConsultApplyMapper;

    //内部类：存储验证码和过期时间
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    private static class SmsCodeInfo {
        private String code;
        private Long expireTime;
    }
    // 验证码有效期 5 分钟（毫秒）
    private static final Long CODE_EXPIRE_TIME = 300L;

    // 内存存储验证码：key=手机号，value=验证码
    private static final ConcurrentHashMap<String, SmsCodeInfo> SMS_CODE_STORE = new ConcurrentHashMap<>();

    /*
    获取律师信息，详细查看
     */
    @Override
    public LawyerDetail getLawyerById(Integer id) {

        //获取了律师信息
        LawyerDetail lawyerDetail = lawyerDetailMapper.selectById(id);
//        System.out.println("用户详细查看律师信息" +  id);
//        System.out.println(lawyerDetail);
        //获取律师的经验
        List<LawyerExperience> experience = lawyerExperienceMapper.selectByLawyerId(id);
        lawyerDetail.setExperience(experience);
        return lawyerDetail;
//        return null;
    }

    /**
     * 用户登录
     * @param account
     * @param password
     */
    @Override
    public LoginInfo login(String account, String password) {
        SysUserInfo sysUserInfo = userMapper.getUserInfoByAccount(account, password);
        if(sysUserInfo != null){
            LoginInfo loginInfo = new LoginInfo();
            loginInfo.setId(sysUserInfo.getId());
            loginInfo.setName(sysUserInfo.getName());
            loginInfo.setAccount(sysUserInfo.getAccount());
            loginInfo.setIsLawyer(sysUserInfo.getIsLawyer());
            loginInfo.setLawyerId(sysUserInfo.getLawyerId());
            loginInfo.setAvatar(sysUserInfo.getAvatar());

            //生成一个令牌，放入数据
            HashMap<String, Object> dataMap = new HashMap<>();
            dataMap.put("id", sysUserInfo.getId());
//            dataMap.put("name", sysUserInfo.getName());
//            dataMap.put("account", sysUserInfo.getAccount());
//            dataMap.put("isLawyer", sysUserInfo.getIsLawyer());
            dataMap.put("lawyerId", sysUserInfo.getLawyerId());
            String jwt = JwtUtils.generateJwt(dataMap);
            loginInfo.setToken(jwt);
            return loginInfo;
        }
        return null;
    }

    /**
     * 根据用户 ID 查询用户信息
     * @param id 用户 ID
     * @return 用户信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class, readOnly = true) // 查询方法加 readOnly 更规范
    public SysUserInfo getUserInfoById(Long id) {
        // 1. 参数合法性校验
        if (id == null || id <= 0) {
            return null;
        }

        // 2. 查询基础用户信息
        SysUserInfo sysUserInfo = userMapper.getUserInfoById(id);
        if (sysUserInfo == null) {
            return null;
        }

        // 3. 构造查询条件 DTO
        GetAppliesByDTO getAppliesByDTO = new GetAppliesByDTO();
        getAppliesByDTO.setUserId(Math.toIntExact(id));
        // 排除已取消状态 4
        getAppliesByDTO.setApplyStatus(4);

        // 4. 总咨询次数（排除已取消）
        int totalConsultations = userConsultApplyMapper.selectByCount(getAppliesByDTO);
        sysUserInfo.setTotalConsultations(totalConsultations);

        // 5. 已解决次数 & 解决率（避免除零错误）
        getAppliesByDTO.setIsResolved(1);
        int resolvedCount = userConsultApplyMapper.selectByCount(getAppliesByDTO);
        if (totalConsultations > 0) {
            sysUserInfo.setSuccessRate(Math.round((float) resolvedCount / totalConsultations * 100));
        } else {
            sysUserInfo.setSuccessRate(0); // 没有咨询时解决率为0
        }

        // 6. 关注律师数量（修复原逻辑：用户咨询过的律师数）
        int followingLawyers = userConsultApplyMapper.selectLawyerCountByUserId(Math.toIntExact(id));
        // 如果是律师，需要减1（去掉自己）
        if (sysUserInfo.getIsLawyer() == 1) {
            followingLawyers = Math.max(followingLawyers - 1, 0);
        }
        sysUserInfo.setFollowingLawyers(followingLawyers);

        return sysUserInfo;
    }

    /**
     * 发送短信验证码（模拟）
     * @param phone 手机号
     * @return 返回生成的验证码（模拟用）
     */
    @Override
    public String sendSmsCode(String phone) {
        // 生成 6 位数字验证码
        String code = String.valueOf((int)((Math.random() * 900000) + 100000));

        // 计算过期时间（当前时间 + 300 秒）
        Long expireTime = System.currentTimeMillis() + CODE_EXPIRE_TIME * 1000;

        // 存储验证码
        SMS_CODE_STORE.put(phone, new SmsCodeInfo(code, expireTime));

        log.info("手机号 {} 的验证码已生成：{}", phone, code);

        return code;
    }

    /**
     * 用户注册
     * @param registerDTO 注册信息
     * @return 登录信息
     */
    @Override
    public LoginInfo register(RegisterDTO registerDTO) {
        String phone = registerDTO.getPhone();
        String inputCode = registerDTO.getCode();

        // 1. 校验验证码是否存在
        SmsCodeInfo smsCodeInfo = SMS_CODE_STORE.get(phone);
        if (smsCodeInfo == null) {
            throw new RuntimeException("验证码不存在或已过期");
        }

        // 2. 校验验证码是否过期
        if (System.currentTimeMillis() > smsCodeInfo.getExpireTime()) {
            SMS_CODE_STORE.remove(phone);
            throw new RuntimeException("验证码已过期");
        }

        // 3. 校验验证码是否正确
        if (!smsCodeInfo.getCode().equals(inputCode)) {
            throw new RuntimeException("验证码错误");
        }

        // 4. 验证码验证通过，删除验证码（一次性使用）
        SMS_CODE_STORE.remove(phone);

        // 5. 创建用户
        SysUserInfo sysUserInfo = new SysUserInfo();
        sysUserInfo.setPhone(phone);
        sysUserInfo.setAccount(phone); // 账号为手机号
        sysUserInfo.setPassword(registerDTO.getPassword());
        sysUserInfo.setName(registerDTO.getName());
        sysUserInfo.setIsLawyer(0); // 普通用户
        sysUserInfo.setTotalConsultations(0);
        sysUserInfo.setSuccessRate(0);
        sysUserInfo.setFollowingLawyers(0);
        sysUserInfo.setRegisterDate(java.time.LocalDateTime.now());
        sysUserInfo.setCreateTime(java.time.LocalDateTime.now());
        sysUserInfo.setUpdateTime(java.time.LocalDateTime.now());
        // 插入数据库
        userMapper.insertUserInfo(sysUserInfo);

        // 6. 生成 token
        LoginInfo loginInfo = new LoginInfo();
        loginInfo.setId(sysUserInfo.getId());
        loginInfo.setName(sysUserInfo.getName());
        loginInfo.setAccount(sysUserInfo.getAccount());
        loginInfo.setIsLawyer(sysUserInfo.getIsLawyer());
        loginInfo.setLawyerId(sysUserInfo.getLawyerId());

        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", sysUserInfo.getId());
        dataMap.put("lawyerId", sysUserInfo.getLawyerId());
        String jwt = JwtUtils.generateJwt(dataMap);
        loginInfo.setToken(jwt);

        log.info("用户注册成功，手机号：{}, 用户 ID: {}", phone, sysUserInfo.getId());

        return loginInfo;
    }

    /**
     * 更新用户信息
     * @param updateUserDTO 更新信息
     * @return 是否成功
     */
    @Override
    public boolean updateUser(UpdateUserDTO updateUserDTO) {
        // 1. 校验用户 ID
        if (updateUserDTO.getId() == null || updateUserDTO.getId() <= 0) {
            throw new RuntimeException("用户 ID 不能为空");
        }

        // 2. 检查用户是否存在
        SysUserInfo existUser = userMapper.getUserInfoById(updateUserDTO.getId());
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 3. 校验手机号和账户的修改规则
        String newPhone = updateUserDTO.getPhone();
        //修改手机号的同时，账户也改为手机号
        updateUserDTO.setAccount(newPhone);
        // 4. 如果手机号被修改，检查新手机号是否已被其他用户使用
        if (newPhone != null && newPhone.trim() != "" && !newPhone.equals(existUser.getPhone())) {
            SysUserInfo phoneExistUser = userMapper.getUserInfoByPhone(newPhone);
            if (phoneExistUser != null && !phoneExistUser.getId().equals(updateUserDTO.getId())) {
                throw new RuntimeException("该手机号已被其他用户使用");
            }
        }

        // 6. 执行更新
        int rows = userMapper.updateUserInfo(updateUserDTO);

        log.info("用户信息更新成功，用户 ID: {}, 更新行数：{}", updateUserDTO.getId(), rows);

        return rows > 0;
    }

    /**
     * 根据手机号查询用户信息
     * @param phone 手机号
     * @return 用户信息
     */
    @Override
    public SysUserInfo getUserInfoByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        return userMapper.getUserInfoByPhone(phone);
    }

}
