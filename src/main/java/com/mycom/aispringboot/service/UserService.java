package com.mycom.aispringboot.service;

import com.mycom.aispringboot.DTO.command.UserLoginCommandDTO;
import com.mycom.aispringboot.DTO.response.UserLoginResponseDTO;
import com.mycom.aispringboot.common.Result;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    public Result<UserLoginResponseDTO> login(UserLoginCommandDTO commandDTO){

        return null;
    }
}
