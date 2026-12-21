package com.gengyibo.lawsystem.aspect;

import com.gengyibo.lawsystem.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class RagAspect {

    @Autowired
    private UserService userService;
}
