package com.mystery.dailyscheduleservice.repository;


import com.mystery.dailyscheduleservice.model.DailySchedule;
import org.springframework.data.r2dbc.repository.R2dbcRepository;


public interface DailyScheduleRepository extends R2dbcRepository<DailySchedule, Long> {

}