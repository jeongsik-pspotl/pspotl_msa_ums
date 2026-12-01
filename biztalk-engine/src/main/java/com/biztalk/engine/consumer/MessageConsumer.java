package com.biztalk.engine.consumer;

import com.biztalk.core.constant.MessagingConstants;
import com.biztalk.core.domain.BizTalkMessage;
import com.biztalk.engine.idempotency.IdempotencyService;
import com.biztalk.engine.service.MessageProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageConsumer {

    private final IdempotencyService idempotencyService;
    private final MessageProcessor messageProcessor;

    @KafkaListener(topics = {
            MessagingConstants.TOPIC_ALIMTALK,
            MessagingConstants.TOPIC_PUSH,
            MessagingConstants.TOPIC_SMS,
            MessagingConstants.TOPIC_LMS
    }, groupId = "${spring.kafka.consumer.group-id}")
    public void consume(BizTalkMessage message) {
        log.info("Consumed message: {} from channel: {}", message.getMessageId(), message.getChannelType());

        if (idempotencyService.isFirstRequest(message.getMessageId())) {
            try {
                messageProcessor.process(message);
                idempotencyService.markAsCompleted(message.getMessageId());
            } catch (Exception e) {
                log.error("Error processing message: {}", message.getMessageId(), e);
                // 에러 발생 시 멱등성 키 유지 또는 만료 처리는 정책에 따라 조정 가능
            }
        } else {
            log.info("Skipping already processed message: {}", message.getMessageId());
        }
    }
}
