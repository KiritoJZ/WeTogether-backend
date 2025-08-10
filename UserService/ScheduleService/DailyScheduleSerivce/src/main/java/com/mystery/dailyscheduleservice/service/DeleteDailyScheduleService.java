package com.mystery.dailyscheduleservice.service;

import com.mystery.dailyscheduleservice.exception.BizException;
import com.mystery.dailyscheduleservice.log.LogPublisher;
import com.mystery.dailyscheduleservice.repository.DailyScheduleRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class DeleteDailyScheduleService {

    private final DailyScheduleRepository dailyScheduleRepository;
    private final LogPublisher logPublisher;

    public DeleteDailyScheduleService(DailyScheduleRepository dailyScheduleRepository, LogPublisher logPublisher) {
        this.dailyScheduleRepository = dailyScheduleRepository;
        this.logPublisher = logPublisher;
    }

    public Mono<Void> deleteDailySchedule(String traceId, long userId, long scheduleId) {
        return dailyScheduleRepository
                .findById(scheduleId)
                .filter(ds -> ds.getUser_id() == userId)   // 确保只能删自己的
                .switchIfEmpty(Mono.error(new BizException(404, "日程不存在或无权限")))
                .doOnSuccess(schedule -> logPublisher.info(traceId, "日程删除成功 scheduleId=" + scheduleId))
                .flatMap(dailyScheduleRepository::delete);
    }
}