package com.juchuanghui.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.entity.ResourceCategoryEntity;

import java.util.List;

/**
 * 资源分类Service
 */
public interface ResourceCategoryService extends IService<ResourceCategoryEntity> {
    
    /**
     * 获取分类列表（用户端）
     */
    List<ResourceCategoryEntity> getCategoryList();
    
    /**
     * 获取分类分页列表（管理端）
     */
    PageResult<ResourceCategoryEntity> getCategoryPage(Integer pageNum, Integer pageSize, String categoryName);
}
