package com.gengyibo.lawsystem.tool;

import com.gengyibo.lawsystem.service.UserService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LawTools {

    @Autowired
    private UserService userService;

    @Tool(name = "getLawyerDetail", value = "根据id获取律师信息")
    public String getLawyerDetail(Integer id){
        return userService.getLawyerById(id).toString();
    }


}
