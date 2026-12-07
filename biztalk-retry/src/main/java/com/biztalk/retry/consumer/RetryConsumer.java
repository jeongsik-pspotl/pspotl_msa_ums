package com.biztalk.retry.consumer;

import com.biztalk.core.constant.MessagingConstants;
import com.biztalk.core.domain.BizTalkMessage;
import com.biztalk.retry.service.RetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RetryConsumer {

    private final RetryService retryService;

    @KafkaListener(topics = MessagingConstants.TOPIC_ERROR_RETRY, groupId = "${spring.kafka.consumer.group-id}")
    public void consume(BizTalkMessage message) {
        log.info("Received retry request for message: {}, current retryCount: {}", message.getMessageId(), message.getRetryCount());
        retryService.handleRetry(message);
    }
}
