package com.gengyibo.lawsystem.entity.humanEntity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class LawyerExperience {
    private Integer id;
    private Integer lawyerId;
    private LocalDate startTime;
    private LocalDate endTime;
    private String experienceContent;
}
