package com.juchuanghui.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资源实体
 */
@Data
@TableName("resource")
public class ResourceEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private Long categoryId;
    
    private String mainImage;
    
    private String description;
    
    private String downloadUrl;
    
    private LocalDate showTime;
    
    /**
     * 上架状态：0-下架，1-上架
     */
    private Integer status;

    private Integer viewCount;

    private Integer downloadCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
