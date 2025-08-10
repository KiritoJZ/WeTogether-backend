package com.mystery.groupservice.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Set;

@Table("groups")
@Getter
@Setter
public class Group {
    @Id
    private Long id;
    private String name;
    private Set<Long> members; // 群成员列表
}