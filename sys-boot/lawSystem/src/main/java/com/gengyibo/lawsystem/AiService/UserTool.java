package com.gengyibo.lawsystem.AiService;

import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.firstPage.UserConsultApplyDto;
import com.gengyibo.lawsystem.dto.lawerDto.GetAppliesByDTO;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.SysUserInfo;
import com.gengyibo.lawsystem.service.LawyerDetailService;
import com.gengyibo.lawsystem.service.UserConsultApplyService;
import com.gengyibo.lawsystem.service.UserService;
import com.gengyibo.lawsystem.utils.JwtUtils;
import com.gengyibo.lawsystem.utils.UserContext;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * 用户工具类，用于AI助手获取用户信息
 */
@Component
@AllArgsConstructor
public class UserTool {


    private final UserService userService;

    @Autowired
    private LawyerDetailService lawyerDetailService;

    @Autowired
    private UserConsultApplyService userConsultApplyService;



    /**
     * 获取当前登录用户的信息
     * @return 当前登录用户的信息
     */
    @Tool(
            name = "getCurrentUserInfo",
            value = "查询当前登录用户个人信息，需严格按以下流程执行："
                    + "1. 调用前必须收集【手机号phone】和【密码password】，支持分开提交，两项均收集齐全方可继续；"
                    + "2. 仅收集到一项时，礼貌提醒用户补充缺失信息，并记录已提交内容；"
                    + "3. 若用户多次提交信息，以最后一次提交的手机号和密码为准；"
                    + "4. 信息收集完成后，需将手机号、密码完整展示给用户，提示用户确认是否正确；"
                    + "5. 仅当用户明确回复“正确”后，方可发起工具调用，未确认前禁止调用；"
                    + "6. 工具调用后，等待返回结果，再将结果整理为简洁易懂的内容，搭配合适表情回复用户，严禁编造、猜测信息；"
                    + "7. 当前登录用户的userId已在系统提示词中提供，直接使用即可，无需向用户询问。"
    )
    public String getCurrentUserInfo(
            @P("用户的手机号") String phone,
            @P("用户的密码") String password,
            @P("当前登录用户的userId") Long userId
    ) {
        //获取当前登录用户的信息
        SysUserInfo userInfo = userService.getUserInfoById(userId);
        if (userInfo != null && password.equals(userInfo.getPassword()) && phone.equals(userInfo.getPhone())) {
            return userInfo.toString();
        }
        return "你无权限查询查看别人的信息，若想查询自己的信息，请重新登录并输入手机号和密码。";
    }

    /*
    AI 自动获取当前登录用户信息（内部专用）
    */
    @Tool(
            name = "getCurrentUser",
            value = "【内部专用工具】自动获取当前登录用户的信息："
                    + "1. 仅用于律师下单等业务流程中**模型主动调用**，禁止随意调用。"
                    + "2. 调用此工具**无需验证手机号、密码**，无需用户确认，直接获取。"
                    + "3. 获取到的用户信息属于**敏感隐私信息，严禁直接展示给用户**。"
                    + "4. 信息**仅模型内部使用**，用于后续订单信息拼接、确认流程等逻辑处理。"
                    + "5. 使用完成后不可单独泄露、不可单独回复给用户。"
                    + "6. 当前登录用户的userId已在系统提示词中提供，直接使用即可，无需向用户询问。"
    )
    public String getCurrentUser(
            @P("当前登录用户的userId") Long userId
    ) {
        return userService.getUserInfoById(userId).toString();
    }

    //实现AI订单的下单功能
    @Tool(name = "AIOrder",
            value = "执行此方法，需要你从对话历史中获取如下信息作为参数：" +
                    "1，律师的id,用户的userId,咨询类型consultType(自己根据对话历史判断咨询类型)," +
                    "咨询标题title(自己根据对话历史判断咨询标题),问题描述详情description(自己根据对话历史判断咨询描述详情)" +
                    "当然，如果咨询类型、咨询标题、咨询描述详情不存在，你则使用默认值。一般来说都有的" +
                    "判断是否是公开分享的isPublicHelp(0-否，1-是)"

    )
    public  String AIOrder(
            @P("律师的id") Integer lawyerId,
            @P("用户的userId") Long userId,
            @P("咨询类型consultType") String consultType,
            @P("咨询标题title") String title,
            @P("问题描述详情description") String description,
            @P("是否公开分享isPublicHelp") Integer isPublicHelp
    ) {
        //现根据律师id查询律师信息
        LawyerDetail lawyerDetail = lawyerDetailService.getLawyerById(lawyerId).getData();
        if (lawyerDetail == null) {
            return "律师不存在";
        }
        //构建订单信息
        UserConsultApplyDto userConsultApplyDto = new UserConsultApplyDto();
        userConsultApplyDto.setUserId(userId);
        userConsultApplyDto.setLawyerId(lawyerId);
        userConsultApplyDto.setConsultType(consultType);
        userConsultApplyDto.setTitle(title);
        userConsultApplyDto.setDescription(description);
        userConsultApplyDto.setLawyerUserId(Math.toIntExact(lawyerDetail.getUserId()));
        userConsultApplyDto.setIsPublicHelp(isPublicHelp);
        userConsultApplyDto.setApplyStatus(1); //默认已接受
        userConsultApplyDto.setIsResolved(0); //默认未解决
        //调用服务层方法下单
        Result<Long> result = userConsultApplyService.submitApply(userConsultApplyDto);
        if (result.getCode().equals(200)) {
            return "AI订单下单成功";
        }
        return "AI订单下单失败";
    }

    // AI辅助律师和用户查询法律咨询申请记录的工具
    @Tool(
            name = "queryConsultApply",
            value = "法律咨询记录查询工具，严格按身份执行查询：\n" +
                    "1. 先调用 getCurrentUser 获取当前登录用户信息，判断身份：isLawyer=1=律师，否则=普通用户\n" +
                    "2. 【普通用户】必须传：userId，不传 lawyerUserId、lawyerId；\n" +
                    "   可选询问：isPublicHelp(0否/1是)、isResolved(0未解决/1已解决)、applyStatus(1待解决/2已拒绝/3待接单/4已取消)\n" +
                    "3. 【律师】必须传：lawyerUserId（=用户userId），不传 userId；可传 lawyerId；\n" +
                    "   可选询问：isResolved(0未解决/1已解决)、applyStatus(1待解决/2已拒绝/4已取消)\n" +
                    "4. 未明确说明的参数必须传 null，禁止传默认值；\n" +
                    "5. 工具返回原始咨询记录列表，由AI负责展示：最新3条，可分页继续查看"
    )
    public String queryConsultApply(
            @P("普通用户的userId，律师不传此字段") Long userId,
            @P("是否公开咨询 0-否 1-是，仅用户可用") Integer isPublicHelp,
            @P("解决状态 0-未解决 1-已解决") Integer isResolved,
            @P("咨询状态 1待解决 2已拒绝 3待接单 4已取消") Integer applyStatus,
            @P("律师专属ID，律师可传") Integer lawyerId,
            @P("律师对应用户ID，律师必须传，值=userId") Integer lawyerUserId
    ) {
        GetAppliesByDTO dto = new GetAppliesByDTO();

        // 关键修复：用户/律师互斥传参
        if (lawyerUserId != null) {
            // 律师查询：只设置 lawyerUserId
            dto.setLawyerUserId(lawyerUserId);
        } else if (userId != null) {
            // 用户查询：只设置 userId
            dto.setUserId(Math.toIntExact(userId));
        }

        if (isPublicHelp != null) dto.setIsPublicHelp(isPublicHelp == 1);
        if (isResolved != null) dto.setIsResolved(isResolved);
        if (applyStatus != null) dto.setApplyStatus(applyStatus);
        if (lawyerId != null) dto.setLawyerId(lawyerId);

        Result<List<UserConsultApplyDto>> result = userConsultApplyService.getAppliesByDto(dto);
        return result.getCode().equals(200) ? result.getData().toString() : "查询失败";
    }















}
