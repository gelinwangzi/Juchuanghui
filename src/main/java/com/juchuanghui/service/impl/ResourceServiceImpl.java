package com.juchuanghui.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.entity.ResourceEntity;
import com.juchuanghui.mapper.ResourceMapper;
import com.juchuanghui.service.ResourceService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 资源Service实现
 */
@Service
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, ResourceEntity> implements ResourceService {

    @Override
    public PageResult<ResourceEntity> getResourceList(Integer pageNum, Integer pageSize, Long categoryId, String keyword) {
        Page<ResourceEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ResourceEntity> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询上架的资源
        wrapper.eq(ResourceEntity::getStatus, 1);
        
        if (categoryId != null) {
            wrapper.eq(ResourceEntity::getCategoryId, categoryId);
        }
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(ResourceEntity::getTitle, keyword);
        }
        
        wrapper.orderByDesc(ResourceEntity::getCreateTime);
        
        Page<ResourceEntity> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public ResourceEntity getResourceDetail(Long id) {
        ResourceEntity resource = this.getById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        return resource;
    }

    @Override
    public PageResult<ResourceEntity> getResourcePage(Integer pageNum, Integer pageSize, String title, 
                                                       Long categoryId, Integer status, 
                                                       LocalDate startDate, LocalDate endDate) {
        Page<ResourceEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ResourceEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(title)) {
            wrapper.like(ResourceEntity::getTitle, title);
        }
        
        if (categoryId != null) {
            wrapper.eq(ResourceEntity::getCategoryId, categoryId);
        }
        
        if (status != null) {
            wrapper.eq(ResourceEntity::getStatus, status);
        }
        
        if (startDate != null) {
            wrapper.ge(ResourceEntity::getCreateTime, startDate.atStartOfDay());
        }
        
        if (endDate != null) {
            wrapper.le(ResourceEntity::getCreateTime, endDate.atTime(23, 59, 59));
        }
        
        wrapper.orderByDesc(ResourceEntity::getCreateTime);
        
        Page<ResourceEntity> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }
}
