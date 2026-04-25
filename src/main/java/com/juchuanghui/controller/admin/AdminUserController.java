package com.juchuanghui.controller.admin;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.UserEntity;
import com.juchuanghui.service.MemberRecordService;
import com.juchuanghui.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * 用户管理Controller（管理端）
 */
@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private MemberRecordService memberRecordService;

    /**
     * 获取用户分页列表
     */
    @GetMapping("/page")
    public Result<PageResult<UserEntity>> getUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String searchKey,
            @RequestParam(required = false) Integer userType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        Page<UserEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(searchKey)) {
            wrapper.and(w -> w.like(UserEntity::getPhone, searchKey)
                    .or().like(UserEntity::getWechatNo, searchKey));
        }
        
        if (userType != null) {
            wrapper.eq(UserEntity::getUserType, userType);
        }
        
        if (startDate != null) {
            wrapper.ge(UserEntity::getRegisterTime, startDate.atStartOfDay());
        }
        
        if (endDate != null) {
            wrapper.le(UserEntity::getRegisterTime, endDate.atTime(23, 59, 59));
        }
        
        wrapper.orderByDesc(UserEntity::getRegisterTime);
        
        Page<UserEntity> result = userService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result<Void> updateUser(@RequestBody UserEntity user) {
        if (user.getId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        userService.updateById(user);
        return Result.success();
    }

    /**
     * 开通会员
     */
    @PutMapping("/activateMember")
    public Result<Void> activateMember(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());

        UserEntity user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setUserType(1); // 设置为付费会员
        userService.updateById(user);

        // 记录会员开通（一个用户只能有一条记录，service层已做幂等处理）
        memberRecordService.recordMember(user.getId(), user.getPhone(), "ADMIN" + System.currentTimeMillis(), java.math.BigDecimal.ZERO, "后台手动开通会员");

        return Result.success();
    }

    /**
     * 取消会员
     */
    @PutMapping("/cancelMember")
    public Result<Void> cancelMember(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());

        UserEntity user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setUserType(0); // 恢复为注册用户
        userService.updateById(user);

        // 删除该用户的会员开通记录
        memberRecordService.removeByUserId(userId);

        return Result.success();
    }
}
