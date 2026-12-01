package com.biztalk.api.service;

import com.biztalk.core.constant.MessagingConstants;
import com.biztalk.core.domain.BizTalkMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaMessageProducer implements MessageProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void send(BizTalkMessage message) {
        String topic = determineTopic(message.getChannelType().name());
        log.info("Publishing message to Kafka topic: {}, MessageId: {}", topic, message.getMessageId());
        
        kafkaTemplate.send(topic, message.getMessageId(), message);
    }

    private String determineTopic(String channelType) {
        return switch (channelType.toUpperCase()) {
            case "ALIMTALK" -> MessagingConstants.TOPIC_ALIMTALK;
            case "PUSH" -> MessagingConstants.TOPIC_PUSH;
            case "SMS" -> MessagingConstants.TOPIC_SMS;
            case "LMS" -> MessagingConstants.TOPIC_LMS;
            default -> throw new IllegalArgumentException("Unsupported channel type: " + channelType);
        };
    }
}
