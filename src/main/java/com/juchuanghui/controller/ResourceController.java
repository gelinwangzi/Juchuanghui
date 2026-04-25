package com.juchuanghui.controller;

import com.juchuanghui.common.PageResult;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.DownloadLogEntity;
import com.juchuanghui.entity.ResourceEntity;
import com.juchuanghui.entity.UserEntity;
import com.juchuanghui.entity.VisitLogEntity;
import com.juchuanghui.mapper.DownloadLogMapper;
import com.juchuanghui.mapper.VisitLogMapper;
import com.juchuanghui.service.ResourceService;
import com.juchuanghui.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 资源Controller（用户端）
 */
@RestController
@RequestMapping("/api/resource")
public class ResourceController {

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private VisitLogMapper visitLogMapper;

    @Autowired
    private DownloadLogMapper downloadLogMapper;

    @Autowired
    private UserService userService;

    /**
     * 获取资源列表
     */
    @GetMapping("/list")
    public Result<PageResult<ResourceEntity>> getResourceList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        PageResult<ResourceEntity> result = resourceService.getResourceList(pageNum, pageSize, categoryId, keyword);
        return Result.success(result);
    }

    /**
     * 获取资源详情
     */
    @GetMapping("/detail/{id}")
    public Result<ResourceEntity> getResourceDetail(@PathVariable Long id) {
        ResourceEntity resource = resourceService.getResourceDetail(id);
        return Result.success(resource);
    }

    /**
     * 记录资源访问
     */
    @PostMapping("/visit/{id}")
    public Result<Void> visitResource(@PathVariable Long id, HttpServletRequest request) {
        ResourceEntity resource = resourceService.getById(id);
        if (resource != null) {
            resource.setViewCount((resource.getViewCount() == null ? 0 : resource.getViewCount()) + 1);
            resourceService.updateById(resource);
        }
        VisitLogEntity log = new VisitLogEntity();
        log.setPage("resource/" + id);
        Object userId = request.getAttribute("userId");
        if (userId != null) {
            log.setUserId((Long) userId);
        }
        log.setIp(getClientIp(request));
        visitLogMapper.insert(log);
        return Result.success();
    }

    /**
     * 下载资源（校验会员身份）
     */
    @PostMapping("/download/{id}")
    public Result<String> downloadResource(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        // 查询用户会员状态
        UserEntity user = userService.getById(userId);
        if (user == null || user.getUserType() == null || user.getUserType() != 1) {
            return Result.error("您还不是会员，请先开通会员");
        }

        ResourceEntity resource = resourceService.getById(id);
        if (resource == null) {
            return Result.error("资源不存在");
        }
        if (resource.getDownloadUrl() == null || resource.getDownloadUrl().isEmpty()) {
            return Result.error("下载地址不存在");
        }

        // 增加下载计数
        resource.setDownloadCount((resource.getDownloadCount() == null ? 0 : resource.getDownloadCount()) + 1);
        resourceService.updateById(resource);

        // 记录下载日志
        DownloadLogEntity log = new DownloadLogEntity();
        log.setResourceId(id);
        log.setUserId(userId);
        downloadLogMapper.insert(log);

        return Result.success(resource.getDownloadUrl());
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
