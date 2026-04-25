package com.juchuanghui.controller.admin;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juchuanghui.common.PageResult;
import com.juchuanghui.common.Result;
import com.juchuanghui.entity.MemberRecordEntity;
import com.juchuanghui.service.MemberRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 会员记录管理Controller（管理端）
 */
@RestController
@RequestMapping("/api/admin/memberRecord")
public class AdminMemberRecordController {

    @Autowired
    private MemberRecordService memberRecordService;

    /**
     * 获取会员记录分页列表
     */
    @GetMapping("/page")
    public Result<PageResult<MemberRecordEntity>> getMemberRecordPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String searchKey) {

        Page<MemberRecordEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MemberRecordEntity> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(searchKey)) {
            wrapper.and(w -> w.like(MemberRecordEntity::getUserPhone, searchKey)
                    .or().like(MemberRecordEntity::getOrderNo, searchKey));
        }

        wrapper.orderByDesc(MemberRecordEntity::getCreateTime);

        Page<MemberRecordEntity> result = memberRecordService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }
}
