package com.juchuanghui.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员开通记录实体
 */
@Data
@TableName("member_record")
public class MemberRecordEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String userPhone;

    private String orderNo;

    private BigDecimal amount;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
