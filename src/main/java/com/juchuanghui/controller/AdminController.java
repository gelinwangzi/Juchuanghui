package com.juchuanghui.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.*;
import com.juchuanghui.mapper.DownloadLogMapper;
import com.juchuanghui.mapper.VisitLogMapper;
import com.juchuanghui.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员Controller
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private ResourceCategoryService resourceCategoryService;

    @Autowired
    private MemberRecordService memberRecordService;

    @Autowired
    private VisitLogMapper visitLogMapper;

    @Autowired
    private DownloadLogMapper downloadLogMapper;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestParam String username, @RequestParam String password) {
        String token = adminService.login(username, password);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        return Result.success(result);
    }

    /**
     * 获取当前登录管理员信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getAdminInfo(HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("adminId");
        AdminEntity admin = adminService.getById(adminId);
        if (admin == null) {
            throw new BusinessException("用户不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("id", admin.getId());
        result.put("username", admin.getUsername());
        result.put("name", admin.getName());
        return Result.success(result);
    }

    /**
     * 工作台统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        // 总资源数
        long resourceCount = resourceService.count();
        // 注册用户数
        long userCount = userService.count();
        // 付费会员数
        long memberCount = userService.count(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUserType, 1));
        // 资源分类数
        long categoryCount = resourceCategoryService.count();
        // 上架资源数
        long publishedCount = resourceService.count(new LambdaQueryWrapper<ResourceEntity>()
                .eq(ResourceEntity::getStatus, 1));

        Map<String, Object> data = new HashMap<>();
        data.put("resourceCount", resourceCount);
        data.put("userCount", userCount);
        data.put("memberCount", memberCount);
        data.put("categoryCount", categoryCount);
        data.put("publishedCount", publishedCount);
        return Result.success(data);
    }

    /**
     * 每日统计数据（最近7天）
     */
    @GetMapping("/dashboard/daily")
    public Result<Map<String, Object>> dailyStats() {
        List<String> dates = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            dates.add(today.minusDays(i).toString());
        }

        List<Integer> registerCounts = new ArrayList<>();
        List<Integer> memberCounts = new ArrayList<>();
        List<Integer> visitCounts = new ArrayList<>();
        List<Integer> downloadCounts = new ArrayList<>();

        for (String dateStr : dates) {
            LocalDateTime start = LocalDate.parse(dateStr).atStartOfDay();
            LocalDateTime end = start.plusDays(1);

            long registerCount = userService.count(new LambdaQueryWrapper<UserEntity>()
                    .ge(UserEntity::getRegisterTime, start)
                    .lt(UserEntity::getRegisterTime, end));
            registerCounts.add((int) registerCount);

            long memberCount = memberRecordService.count(new LambdaQueryWrapper<MemberRecordEntity>()
                    .ge(MemberRecordEntity::getCreateTime, start)
                    .lt(MemberRecordEntity::getCreateTime, end));
            memberCounts.add((int) memberCount);

            long visitCount = visitLogMapper.selectCount(new LambdaQueryWrapper<VisitLogEntity>()
                    .ge(VisitLogEntity::getCreateTime, start)
                    .lt(VisitLogEntity::getCreateTime, end));
            visitCounts.add((int) visitCount);

            long downloadCount = downloadLogMapper.selectCount(new LambdaQueryWrapper<DownloadLogEntity>()
                    .ge(DownloadLogEntity::getCreateTime, start)
                    .lt(DownloadLogEntity::getCreateTime, end));
            downloadCounts.add((int) downloadCount);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("registerCounts", registerCounts);
        result.put("memberCounts", memberCounts);
        result.put("visitCounts", visitCounts);
        result.put("downloadCounts", downloadCounts);
        return Result.success(result);
    }
}
