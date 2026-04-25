package com.juchuanghui.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 访问日志实体
 */
@Data
@TableName("visit_log")
public class VisitLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String page;

    private Long userId;

    private String ip;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
