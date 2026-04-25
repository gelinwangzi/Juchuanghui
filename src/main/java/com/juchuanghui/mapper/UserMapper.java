package com.juchuanghui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.juchuanghui.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
}
