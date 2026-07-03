package com.mycom.aispringboot.controller;

import com.mycom.aispringboot.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class Test {
    @GetMapping("/test")
    public Result<String> test(){
//        Result result = new Result();
//        result.setCode("200");
//        System.out.println(result.getCode());
        return Result.ok("hello world");
    }


}
