package com.juchuanghui.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.entity.ResourceCategoryEntity;
import com.juchuanghui.mapper.ResourceCategoryMapper;
import com.juchuanghui.service.ResourceCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 资源分类Service实现
 */
@Service
public class ResourceCategoryServiceImpl extends ServiceImpl<ResourceCategoryMapper, ResourceCategoryEntity> implements ResourceCategoryService {

    @Override
    public List<ResourceCategoryEntity> getCategoryList() {
        return this.list(new LambdaQueryWrapper<ResourceCategoryEntity>()
                .eq(ResourceCategoryEntity::getStatus, 1)
                .orderByAsc(ResourceCategoryEntity::getSort));
    }

    @Override
    public PageResult<ResourceCategoryEntity> getCategoryPage(Integer pageNum, Integer pageSize, String categoryName) {
        Page<ResourceCategoryEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ResourceCategoryEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(categoryName)) {
            wrapper.like(ResourceCategoryEntity::getCategoryName, categoryName);
        }
        
        wrapper.orderByAsc(ResourceCategoryEntity::getSort);
        
        Page<ResourceCategoryEntity> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }
}
