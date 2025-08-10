package com.mystery.dailyscheduleservice.service;

import com.mystery.dailyscheduleservice.exception.BizException;
import com.mystery.dailyscheduleservice.log.LogPublisher;
import com.mystery.dailyscheduleservice.model.DailySchedule;
import com.mystery.dailyscheduleservice.repository.DailyScheduleRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalTime;

@Service
public class CreateDailyScheduleService {

    private final DailyScheduleRepository dailyScheduleRepository;
    private final LogPublisher logPublisher;

    public CreateDailyScheduleService(DailyScheduleRepository dailyScheduleRepository, LogPublisher logPublisher) {
        this.dailyScheduleRepository = dailyScheduleRepository;
        this.logPublisher = logPublisher;
    }

    public Mono<DailySchedule> createDailySchedule(String traceId, long userId,
                                                   LocalTime startTime,
                                                   LocalTime endTime,
                                                   String activity,
                                                   byte showKind,
                                                   byte scheduleTableNum) {

        if (startTime.isAfter(endTime)) {
            return Mono.error(new BizException(400, "开始时间不能晚于结束时间"));
        }

        return dailyScheduleRepository.save(new DailySchedule(userId, startTime, endTime, activity, showKind, scheduleTableNum))
                .doOnSuccess(schedule -> logPublisher.info(traceId, "日程创建成功 scheduleId=" + schedule.getSchedule_id()))
                .onErrorResume(e -> Mono.error(new BizException(500, "保存日程失败: " + e.getMessage())));
    }
}