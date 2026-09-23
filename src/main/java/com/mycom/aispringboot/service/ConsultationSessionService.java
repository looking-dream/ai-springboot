package com.mycom.aispringboot.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.mycom.aispringboot.dto.command.ConsultationSessionCreateDto;
import com.mycom.aispringboot.entity.ConsultationSession;
import com.mycom.aispringboot.entity.User;
import com.mycom.aispringboot.mapper.ConsultationSessionMapper;
import com.mycom.aispringboot.mapper.UserMapper;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;

@Service
public class ConsultationSessionService {
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private ConsultationSessionMapper consultationSessionMapper;
    
    public ConsultationSession createSession(Long userId, ConsultationSessionCreateDto createDto){
        // 验证用户是否存在
        User user = userMapper.selectById(userId);
        if(user != null){
            // 创建数据库的会话记录
            ConsultationSession session = ConsultationSession.builder()
                    .userId(userId)
                    .sessionTitle(createDto.getSessionTitle())
                    .startedAt(LocalDateTime.now())
                    .build();
            // 如果未提供标题
            if(StrUtil.isBlank(createDto.getSessionTitle())){
                session.setSessionTitle("宁渡AI助手 - " + DateUtil.format(LocalDateTime.now(), "MM-dd HH:mm"));
            }

            // 插入记录
            consultationSessionMapper.insert(session);
            return session;
        }
        
        return null;
    }
}
