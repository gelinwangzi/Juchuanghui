package com.juchuanghui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.juchuanghui.entity.AdminEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员Mapper
 */
@Mapper
public interface AdminMapper extends BaseMapper<AdminEntity> {
}
