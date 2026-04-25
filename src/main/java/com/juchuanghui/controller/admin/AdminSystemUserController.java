package com.juchuanghui.controller.admin;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.AdminEntity;
import com.juchuanghui.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 系统用户管理Controller（管理端）
 */
@RestController
@RequestMapping("/api/admin/systemUser")
public class AdminSystemUserController {

    @Autowired
    private AdminService adminService;

    /**
     * 获取系统用户分页列表
     */
    @GetMapping("/page")
    public Result<PageResult<AdminEntity>> getSystemUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String searchKey) {

        Page<AdminEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AdminEntity> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(searchKey)) {
            wrapper.and(w -> w.like(AdminEntity::getUsername, searchKey)
                    .or().like(AdminEntity::getName, searchKey));
        }

        wrapper.orderByDesc(AdminEntity::getCreateTime);

        Page<AdminEntity> result = adminService.page(page, wrapper);
        // 不返回密码
        for (AdminEntity admin : result.getRecords()) {
            admin.setPassword(null);
        }
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    /**
     * 新增系统用户
     */
    @PostMapping("/add")
    public Result<Void> addSystemUser(@RequestBody AdminEntity admin, HttpServletRequest request) {
        Long currentAdminId = (Long) request.getAttribute("adminId");
        AdminEntity currentAdmin = adminService.getById(currentAdminId);

        // 只有超级管理员才能新增用户
        if (currentAdmin == null || !"admin".equals(currentAdmin.getUsername())) {
            throw new BusinessException("无权新增用户");
        }

        if (StrUtil.isBlank(admin.getUsername())) {
            throw new BusinessException("账号不能为空");
        }
        if (StrUtil.isBlank(admin.getPassword())) {
            throw new BusinessException("密码不能为空");
        }

        // 检查账号是否已存在
        AdminEntity exist = adminService.getOne(new LambdaQueryWrapper<AdminEntity>()
                .eq(AdminEntity::getUsername, admin.getUsername()));
        if (exist != null) {
            throw new BusinessException("账号已存在");
        }

        // BCrypt加密密码
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        admin.setPassword(encoder.encode(admin.getPassword()));

        if (admin.getStatus() == null) {
            admin.setStatus(1);
        }

        adminService.save(admin);
        return Result.success();
    }

    /**
     * 更新系统用户
     */
    @PutMapping("/update")
    public Result<Void> updateSystemUser(@RequestBody AdminEntity admin, HttpServletRequest request) {
        if (admin.getId() == null) {
            throw new BusinessException("用户ID不能为空");
        }

        Long currentAdminId = (Long) request.getAttribute("adminId");
        AdminEntity currentAdmin = adminService.getById(currentAdminId);

        // 非超级管理员只能修改自己
        if (currentAdmin != null && !"admin".equals(currentAdmin.getUsername())
                && !currentAdminId.equals(admin.getId())) {
            throw new BusinessException("无权修改其他账号信息");
        }

        AdminEntity exist = adminService.getById(admin.getId());
        if (exist == null) {
            throw new BusinessException("用户不存在");
        }

        // 不允许修改账号
        admin.setUsername(null);

        // 如果密码不为空，则加密
        if (StrUtil.isNotBlank(admin.getPassword())) {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            admin.setPassword(encoder.encode(admin.getPassword()));
        } else {
            admin.setPassword(null);
        }

        adminService.updateById(admin);
        return Result.success();
    }

    /**
     * 删除系统用户
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteSystemUser(@PathVariable Long id, HttpServletRequest request) {
        AdminEntity admin = adminService.getById(id);
        if (admin == null) {
            throw new BusinessException("用户不存在");
        }

        Long currentAdminId = (Long) request.getAttribute("adminId");
        AdminEntity currentAdmin = adminService.getById(currentAdminId);

        // 超级管理员不能删除
        if ("admin".equals(admin.getUsername())) {
            throw new BusinessException("超级管理员不能删除");
        }

        // 非超级管理员只能删除自己
        if (currentAdmin != null && !"admin".equals(currentAdmin.getUsername())
                && !currentAdminId.equals(id)) {
            throw new BusinessException("无权删除其他账号");
        }

        adminService.removeById(id);
        return Result.success();
    }
}
