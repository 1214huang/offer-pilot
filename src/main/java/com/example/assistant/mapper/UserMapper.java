package com.example.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.assistant.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表的数据库操作接口。
 * 继承 BaseMapper 后，MyBatis-Plus 自动提供 insert/selectById/selectOne 等方法。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
