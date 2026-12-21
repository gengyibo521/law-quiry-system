package com.gengyibo.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.gengyibo.entity.Appointment;

public interface AppointmentService extends IService<Appointment> {
    Appointment getOne(Appointment appointment);
}
