package com.juchuanghui.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@TableName("user")
public class UserEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String phone;
    
    private String wechatNo;
    
    /**
     * 用户类型：0-注册用户，1-付费会员
     */
    private Integer userType;
    
    /**
     * 用户状态：0-禁用，1-正常
     */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime registerTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
