package com.mycom.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mycom.aispringboot.DTO.command.UserLoginCommandDTO;
import com.mycom.aispringboot.DTO.response.UserLoginResponseDTO;
import com.mycom.aispringboot.common.Result;
import com.mycom.aispringboot.entity.User;
import com.mycom.aispringboot.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    public Result<UserLoginResponseDTO> login(UserLoginCommandDTO commandDTO){
        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, commandDTO.getUsername())
                .or()
                .eq(User::getEmail, commandDTO.getUsername());
        // 调用MP API查询
        User user = userMapper.selectOne(queryWrapper);
        return null;
    }
}
