package com.juchuanghui.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.ResourceCategoryEntity;
import com.juchuanghui.service.ResourceCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 资源分类管理Controller（管理端）
 */
@RestController
@RequestMapping("/api/admin/category")
public class AdminResourceCategoryController {

    @Autowired
    private ResourceCategoryService resourceCategoryService;

    /**
     * 获取分类分页列表
     */
    @GetMapping("/page")
    public Result<PageResult<ResourceCategoryEntity>> getCategoryPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String categoryName) {
        PageResult<ResourceCategoryEntity> result = resourceCategoryService.getCategoryPage(pageNum, pageSize, categoryName);
        return Result.success(result);
    }

    /**
     * 新增分类
     */
    @PostMapping("/add")
    public Result<Void> addCategory(@RequestBody ResourceCategoryEntity category) {
        resourceCategoryService.save(category);
        return Result.success();
    }

    /**
     * 更新分类
     */
    @PutMapping("/update")
    public Result<Void> updateCategory(@RequestBody ResourceCategoryEntity category) {
        if (category.getId() == null) {
            throw new BusinessException("分类ID不能为空");
        }
        resourceCategoryService.updateById(category);
        return Result.success();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        resourceCategoryService.removeById(id);
        return Result.success();
    }

    /**
     * 更新分类名称
     */
    @PutMapping("/updateName")
    public Result<Void> updateName(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String categoryName = params.get("categoryName").toString();
        
        ResourceCategoryEntity category = resourceCategoryService.getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        category.setCategoryName(categoryName);
        resourceCategoryService.updateById(category);
        return Result.success();
    }
}
