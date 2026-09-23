package com.mycom.aispringboot.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mycom.aispringboot.entity.ConsultationMessage;

@Mapper
public interface ConsultationMessageMapper extends BaseMapper<ConsultationMessage> {
    
}
