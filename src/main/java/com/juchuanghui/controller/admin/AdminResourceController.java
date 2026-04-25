package com.juchuanghui.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.ResourceEntity;
import com.juchuanghui.service.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * 资源管理Controller（管理端）
 */
@RestController
@RequestMapping("/api/admin/resource")
public class AdminResourceController {

    @Autowired
    private ResourceService resourceService;

    /**
     * 获取资源分页列表
     */
    @GetMapping("/page")
    public Result<PageResult<ResourceEntity>> getResourcePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        PageResult<ResourceEntity> result = resourceService.getResourcePage(pageNum, pageSize, title, categoryId, status, startDate, endDate);
        return Result.success(result);
    }

    /**
     * 新增资源
     */
    @PostMapping("/add")
    public Result<Void> addResource(@RequestBody ResourceEntity resource) {
        resourceService.save(resource);
        return Result.success();
    }

    /**
     * 更新资源
     */
    @PutMapping("/update")
    public Result<Void> updateResource(@RequestBody ResourceEntity resource) {
        if (resource.getId() == null) {
            throw new BusinessException("资源ID不能为空");
        }
        resourceService.updateById(resource);
        return Result.success();
    }

    /**
     * 删除资源
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteResource(@PathVariable Long id) {
        resourceService.removeById(id);
        return Result.success();
    }

    /**
     * 获取资源详情
     */
    @GetMapping("/detail/{id}")
    public Result<ResourceEntity> getResourceDetail(@PathVariable Long id) {
        ResourceEntity resource = resourceService.getById(id);
        return Result.success(resource);
    }

    /**
     * 更新资源状态（上下架）
     */
    @PutMapping("/updateStatus")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        ResourceEntity resource = resourceService.getById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        
        resource.setStatus(status);
        resourceService.updateById(resource);
        return Result.success();
    }
}
