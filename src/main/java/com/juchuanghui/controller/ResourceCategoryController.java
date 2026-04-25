package com.juchuanghui.controller;

import com.juchuanghui.common.Result;
import com.juchuanghui.entity.ResourceCategoryEntity;
import com.juchuanghui.service.ResourceCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 资源分类Controller（用户端）
 */
@RestController
@RequestMapping("/api/category")
public class ResourceCategoryController {

    @Autowired
    private ResourceCategoryService resourceCategoryService;

    /**
     * 获取分类列表
     */
    @GetMapping("/list")
    public Result<List<ResourceCategoryEntity>> getCategoryList() {
        List<ResourceCategoryEntity> list = resourceCategoryService.getCategoryList();
        return Result.success(list);
    }
}
