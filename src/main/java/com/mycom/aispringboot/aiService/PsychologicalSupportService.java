package com.mycom.aispringboot.aiService;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.mycom.aispringboot.dto.command.ConsultationSessionCreateDto;
import com.mycom.aispringboot.dto.response.ConsultationMessageResponseDTO;
import com.mycom.aispringboot.entity.ConsultationSession;
import com.mycom.aispringboot.service.ConsultationSessionService;
import com.mycom.aispringboot.service.ConsultationMessageService;

import jakarta.annotation.Resource;
import reactor.core.publisher.Flux;

@Service
public class PsychologicalSupportService {
    @Resource
    @Qualifier("open-ai")
    private ChatClient chatClient;

    @Resource
    private ChatMemory chatMemory;

    @Resource
    private ConsultationSessionService consultationSessionService;
    
    @Resource
    private ConsultationMessageService consultationMessageService;
    
    public StructOutPut.StreamChatSession startSession(Long userId, ConsultationSessionCreateDto createDto){
        // 创建数据库的会话记录
        ConsultationSession consultationSession = consultationSessionService.createSession(userId, createDto);

        // 将初始用户消息保存到Message表
        consultationMessageService.saveUserMessage(consultationSession.getId(), createDto.getInitialMessage(), null);

        // 创建会话信息
        String sessionId = "session_" + consultationSession.getId();
        return new StructOutPut.StreamChatSession(
                sessionId,
                userId,
                createDto.getInitialMessage(),
                System.currentTimeMillis(),
                System.currentTimeMillis() + 86400000L, // 24小时
                1,
                "ACTIVE"
        );
    }

    public Flux<String> streamPsychologicalChat(String sessionId, String userMessage){
        // 创建响应流
        return Flux.create(sink -> {
            // sink.next("数据1") // 发送数据
            // sink.complete(); // 完成流
            // sink.error(exception); // 发送错误
            Long dbSessionId = extractSessionId(sessionId);
            if(dbSessionId == null){
                sink.error(new RuntimeException("会话Id格式错误"));
                return;
            }
            // 是否为初始消息
            boolean isInitialMessage = false;
            // 检查是否为初始消息，避免重复保存
            Integer messageCount = consultationMessageService.getMessageCountBySessionId(dbSessionId);
            if(messageCount == 1){
                ConsultationMessageResponseDTO lastMessage = consultationMessageService.getLastMessageBySessionId(dbSessionId);
                if(lastMessage != null && lastMessage.getSenderType() == 1 && userMessage.equals(lastMessage.getContent())){
                    isInitialMessage = true;
                }
            }
            if(!isInitialMessage){
                // 保存用户消息到数据库
                consultationMessageService.saveUserMessage(dbSessionId, userMessage, null);
            }
            
            // 进行流式对话
            // 生成对话记忆管理
            String conversationId = "conversation_" + sessionId;
            // 构建系统提示词
            List<Message> userMessages = new ArrayList<>();
            userMessages.add(new UserMessage(userMessage));
            chatMemory.add(conversationId, userMessages);
            // 构建提示词
            Prompt prompt = new Prompt(List.of(
                    new SystemMessage(PromptManage.PSYCHOLOGICAL_SUPPORT_SYSTEM_PROMPT)
            ));

            // 用于存储AI完整的响应
            StringBuilder fullResponse = new StringBuilder();

            // 使用chatClient发送消息到OpenAI API
            chatClient.prompt(prompt)
                    .user(userMessage)
                    .advisors(advisorSpec -> advisorSpec.param(chatMemory.CONVERSATION_ID, conversationId))
                    .stream()
                    .content()
                    .doOnNext(Fragment -> {
                        fullResponse.append(Fragment);
                        sink.next(Fragment);
                    })
                    .doOnComplete(() -> {
                        String completeRes = fullResponse.toString();
                        // 将AI返回的内容保存到数据库
                        consultationMessageService.saveAiMessage(dbSessionId, completeRes, "openai");
                        // 添加AI回复到chatMemory
                        List<Message> aiMessages = new ArrayList<>();
                        aiMessages.add(new AssistantMessage(completeRes));
                        chatMemory.add(conversationId, aiMessages);

                        sink.complete();
                    })
                    .doOnError(error -> {
                        sink.error(error);
                    })
                    .subscribe(); // 订阅并启动流
        });
    }

    // 获取参数中的sessionId
    private Long extractSessionId(String sessionId){
        if(sessionId != null && sessionId.startsWith("session_")){
            String idStr = sessionId.substring("session_".length());    
            return Long.parseLong(idStr);
        }
        return null;
    }
}
