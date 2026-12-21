package com.gengyibo.lawsystem.controller.user;

import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.regist.RegisterDTO;
import com.gengyibo.lawsystem.dto.regist.SmsCodeDTO;
import com.gengyibo.lawsystem.dto.user.UpdateUserDTO;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.LoginInfo;
import com.gengyibo.lawsystem.entity.humanEntity.SysUserInfo;
import com.gengyibo.lawsystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/api/v1")
@Slf4j
@Tag(name = "用户")
public class UserController {

    @Autowired
    private UserService userService;

    /*
    用户详细查看律师信息(包括基本信息和经验信息)
     */
    @GetMapping("/user/{id}")
    @Operation(summary = "用户详细查看律师信息")
    public Result<Object> getUser(@PathVariable Integer id) {
//        System.out.println("用户详细查看律师信息" +  id);
        log.info("用户详细查看律师信息" +  id);
        LawyerDetail lawyerDetail = userService.getLawyerById(id);
        return Result.success(lawyerDetail);
    }

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<Object> LoginController (@RequestBody SysUserInfo sysUserInfo , HttpSession session) {
        LoginInfo loginInfo = userService.login( sysUserInfo.getAccount(), sysUserInfo.getPassword());
        if(loginInfo != null){
            // 保存 token 和用户名到 session，在聊天时候使用
            session.setAttribute("token", loginInfo.getToken());
            session.setAttribute("user", loginInfo.getName());
            return Result.success(loginInfo);
        }
        return Result.error("用户名或密码错误~");
    }

    /**
     * 根据用户 ID 查询用户详细信息
     * @param id 用户 ID
     * @return 用户信息
     */
    @GetMapping("/userInfo/{id}")
    @Operation(summary = "根据用户 ID 查询用户详细信息")
    public Result<SysUserInfo> getUserInfoById(@PathVariable Long id) {
        log.info("根据用户 ID 查询用户详细信息，ID: {}", id);

        // 参数校验
        if (id == null || id <= 0) {
            return Result.error(400, "用户 ID 必须为正整数");
        }

        SysUserInfo sysUserInfo = userService.getUserInfoById(id);

        if (sysUserInfo != null) {
            // 不返回密码字段
            sysUserInfo.setPassword(null);
            return Result.success(sysUserInfo);
        } else {
            return Result.error(404, "用户不存在");
        }
    }

    /**
     * 发送短信验证码（模拟）
     * @param smsCodeDTO 手机号
     * @return 发送结果
     */
    @Operation(summary = "发送短信验证码")
    @PostMapping("/sendSmsCode")
    public Result<Object> sendSmsCode(@RequestBody SmsCodeDTO smsCodeDTO) {
        String phone = smsCodeDTO.getPhone();

        log.info("接收到发送验证码请求，手机号：{}", phone);

        // 1. 校验手机号格式（中国大陆 11 位手机号）
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error(400, "手机号格式不正确");
        }

        //2. 检查手机号是否已被注册
        SysUserInfo existUser = userService.getUserInfoByPhone(phone);
        if (existUser != null) {
            return Result.error(400, "该手机号已注册");
        }

        // 3. 生成验证码并保存（5 分钟有效期）
        String code = userService.sendSmsCode(phone);

        log.info("验证码发送成功，手机号：{}, 验证码：{}（模拟）", phone, code);

        // 4. 返回成功，并将验证码返回给前端（模拟）
        HashMap<String, Object> resultData = new HashMap<>();
        resultData.put("message", "发送成功");
        resultData.put("code", code); // 模拟环境返回验证码

        return Result.success(resultData);
    }
    /**
     * 用户注册
     * @param registerDTO 注册信息
     * @return 注册结果
     */
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Object> register(@RequestBody RegisterDTO registerDTO) {
        String phone = registerDTO.getPhone();
        String code = registerDTO.getCode();

        log.info("接收到用户注册请求，手机号：{}, 验证码：{}", phone, code);

        // 1. 校验手机号格式
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error(400, "手机号格式不正确");
        }

        // 2. 校验必填字段
        if (code == null || code.trim().isEmpty()) {
            return Result.error(400, "验证码不能为空");
        }
        if (registerDTO.getPassword() == null || registerDTO.getPassword().trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }
        if (registerDTO.getName() == null || registerDTO.getName().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }

        try {
            // 3. 调用服务层进行注册
            LoginInfo loginInfo = userService.register(registerDTO);

            log.info("用户注册成功，手机号：{}, 用户 ID: {}", phone, loginInfo.getId());
            return Result.success(loginInfo);
        } catch (RuntimeException e) {
            log.error("注册失败：{}", e.getMessage());
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 更新用户信息
     * @param updateUserDTO 更新信息
     * @return 更新结果
     */
    @Operation(summary = "更新用户信息")
    @PutMapping("/user")
    public Result<Object> updateUser(@RequestBody UpdateUserDTO updateUserDTO) {
        log.info("接收到更新用户信息请求，用户 ID: {}", updateUserDTO.getId());

        // 1. 校验必填字段
        if (updateUserDTO.getId() == null || updateUserDTO.getId() <= 0) {
            return Result.error(400, "用户 ID 不能为空");
        }

        try {
            // 2. 调用服务层进行更新
            boolean success = userService.updateUser(updateUserDTO);

            if (success) {
                log.info("用户信息更新成功，用户 ID: {}", updateUserDTO.getId());
                return Result.success("更新成功");
            } else {
                log.warn("用户信息更新失败，用户 ID: {}", updateUserDTO.getId());
                return Result.error(500, "更新失败");
            }
        } catch (RuntimeException e) {
            log.error("更新用户信息失败：{}", e.getMessage());
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 根据手机号查询用户信息（只能查询自己的信息）
     * @param phone 手机号
     * @return 用户信息
     */
    @GetMapping("/userInfo/phone/{phone}")
    @Operation(summary = "根据手机号查询用户信息")
    public Result<SysUserInfo> getUserInfoByPhone(@PathVariable String phone) {
        log.info("根据手机号查询用户信息，手机号: {}", phone);

        // 1. 校验手机号格式
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error(400, "手机号格式不正确");
        }

        // 2. 获取当前登录用户ID
        Long currentUserId = com.gengyibo.lawsystem.utils.UserContext.getUserId();
        if (currentUserId == null) {
            return Result.error(401, "请先登录");
        }

        // 3. 根据手机号查询用户信息
        SysUserInfo sysUserInfo = userService.getUserInfoByPhone(phone);

        if (sysUserInfo != null) {
            // 4. 验证是否是当前登录用户的信息
            if (!sysUserInfo.getId().equals(currentUserId)) {
                return Result.error(403, "无权查询他人信息");
            }
            // 不返回密码字段
            sysUserInfo.setPassword(null);
            return Result.success(sysUserInfo);
        } else {
            return Result.error(404, "用户不存在");
        }
    }




}
