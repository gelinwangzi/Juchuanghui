package com.juchuanghui.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.entity.ResourceEntity;

import java.time.LocalDate;

/**
 * 资源Service
 */
public interface ResourceService extends IService<ResourceEntity> {
    
    /**
     * 获取资源列表（用户端）
     */
    PageResult<ResourceEntity> getResourceList(Integer pageNum, Integer pageSize, Long categoryId, String keyword);
    
    /**
     * 获取资源详情
     */
    ResourceEntity getResourceDetail(Long id);
    
    /**
     * 获取资源分页列表（管理端）
     */
    PageResult<ResourceEntity> getResourcePage(Integer pageNum, Integer pageSize, String title, 
                                                Long categoryId, Integer status, 
                                                LocalDate startDate, LocalDate endDate);
}
