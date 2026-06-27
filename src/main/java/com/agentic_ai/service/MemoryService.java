package com.agentic_ai.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemoryService {

    private final StringRedisTemplate redisTemplate;
    private static final int MAX_HISTORY=10;
    private static final String PREFIX = "chat:session:";

    public void addMessage(String sessionId, String role, String content){
        String key= PREFIX + sessionId;
        String message= role + ": " + content;
        redisTemplate.opsForList().rightPush(key,message);
        redisTemplate.opsForList().trim(key, -MAX_HISTORY,-1);
    }

    public List<String> getHistory(String sessionId){
        String key= PREFIX + sessionId;
        List<String> history = redisTemplate.opsForList().range(key,0,-1);
        return history!=null ? history: new ArrayList<>();
    }

    public void clearHistory(String sessionId){
        redisTemplate.delete(PREFIX+sessionId);
    }
}
