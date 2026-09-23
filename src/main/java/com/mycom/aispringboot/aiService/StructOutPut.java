package com.mycom.aispringboot.aiService;

public class StructOutPut {
    public record StreamChatSession(
        String sessionId,
        Long userHash,
        String initialMessage,
        Long startTime,
        Long expiryTime,
        Integer messageCount,
        String status
    ){

    }
    
}
