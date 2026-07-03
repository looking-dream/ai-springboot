package com.mycom.aispringboot.controller;


import com.mycom.aispringboot.common.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class User {
    @PostMapping("/login")
    public Result<String> login(){
        
        return null;
    }

}
