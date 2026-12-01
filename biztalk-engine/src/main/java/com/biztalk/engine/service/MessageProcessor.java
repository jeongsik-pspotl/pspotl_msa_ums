package com.biztalk.engine.service;

import com.biztalk.core.domain.BizTalkMessage;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MessageProcessor {

    @RateLimiter(name = "externalApi")
    @CircuitBreaker(name = "externalApi", fallbackMethod = "fallbackSend")
    public void process(BizTalkMessage message) {
        log.info("Processing message: {}", message.getMessageId());
        
        // TODO: 실제 MockServer 또는 외부 벤더 API 호출 로직 추가 예정
        // 현재는 뼈대만 구현
        simulateExternalCall(message);
    }

    private void simulateExternalCall(BizTalkMessage message) {
        log.info("Calling external API for channel: {}, messageId: {}", message.getChannelType(), message.getMessageId());
    }

    public void fallbackSend(BizTalkMessage message, Throwable t) {
        log.error("Fallback triggered for message: {}. Reason: {}", message.getMessageId(), t.getMessage());
        // TODO: Retry 토픽으로 발행하거나 DLQ 처리 로직 추가 예정
    }
}
