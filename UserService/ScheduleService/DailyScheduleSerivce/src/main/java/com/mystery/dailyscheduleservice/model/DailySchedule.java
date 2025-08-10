package com.mystery.dailyscheduleservice.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalTime;

@Table("daily_schedules")
@Getter
@Setter
public class DailySchedule {
    @Id
    @Column("id")
    private long schedule_id;

    @Column("user_id")
    private long user_id;

    @Column("start_time")
    private LocalTime startTime;

    @Column("end_time")
    private LocalTime endTime;

    @Column("activity")
    private String activity;

    @Column("show_kind")
    private byte showKind;

    @Column("schedule_table_num")
    private byte scheduleTableNum;

    public DailySchedule(long user_id, LocalTime startTime, LocalTime endTime, String activity, byte showKind, byte scheduleTableNum) {
       this.user_id = user_id;
       this.startTime = startTime;
       this.endTime = endTime;
       this.activity = activity;
       this.showKind = showKind;
       this.scheduleTableNum = scheduleTableNum;
    }
}