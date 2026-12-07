package com.biztalk.retry.service;

import com.biztalk.core.constant.MessagingConstants;
import com.biztalk.core.domain.BizTalkMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetryService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final int MAX_RETRY_COUNT = 3;

    public void handleRetry(BizTalkMessage message) {
        int nextRetryCount = message.getRetryCount() + 1;
        
        if (nextRetryCount <= MAX_RETRY_COUNT) {
            log.info("Retrying message: {}, Attempt: {}/{}", message.getMessageId(), nextRetryCount, MAX_RETRY_COUNT);
            
            BizTalkMessage retryMessage = BizTalkMessage.builder()
                    .messageId(message.getMessageId())
                    .userId(message.getUserId())
                    .channel(message.getChannel())
                    .receiverNum(message.getReceiverNum())
                    .content(message.getContent())
                    .templateCode(message.getTemplateCode())
                    .retryCount(nextRetryCount)
                    .createdAt(message.getCreatedAt())
                    .build();

            // 원본 채널 토픽으로 재발행 (또는 별도의 지연 큐 활용 가능)
            String topic = determineTopic(message.getChannel().name());
            kafkaTemplate.send(topic, retryMessage.getMessageId(), retryMessage);
        } else {
            log.error("Max retry reached for message: {}. Moving to DLQ.", message.getMessageId());
            kafkaTemplate.send(MessagingConstants.TOPIC_ERROR_DEAD, message.getMessageId(), message);
        }
    }

    private String determineTopic(String channelType) {
        return switch (channelType.toUpperCase()) {
            case "ALIMTALK" -> MessagingConstants.TOPIC_ALIMTALK;
            case "PUSH" -> MessagingConstants.TOPIC_PUSH;
            case "SMS" -> MessagingConstants.TOPIC_SMS;
            case "LMS" -> MessagingConstants.TOPIC_LMS;
            default -> MessagingConstants.TOPIC_ERROR_DEAD;
        };
    }
}
