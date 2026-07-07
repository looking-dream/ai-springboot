package com.mycom.aispringboot.controller;


import  com.mycom.aispringboot.DTO.command.UserLoginCommandDTO;
import com.mycom.aispringboot.DTO.response.UserLoginResponseDTO;
import com.mycom.aispringboot.common.Result;
import com.mycom.aispringboot.service.UserService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class User {
    @Resource
    private UserService userService;
    @PostMapping("/login")
    public Result<UserLoginResponseDTO> login(@Valid @RequestBody UserLoginCommandDTO commandDTO){
        System.out.println(commandDTO.getUsername());
        System.out.println(commandDTO.getPassword());
        // 调用服务层登录方法
        Result<UserLoginResponseDTO> result = userService.login(commandDTO);
        // 返回结果
        return result;
    }

}
