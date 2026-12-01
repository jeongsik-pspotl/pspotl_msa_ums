package com.biztalk.api.controller;

import com.biztalk.api.service.MessageProducer;
import com.biztalk.core.domain.BizTalkMessage;
import com.biztalk.core.domain.ChannelType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessageSendController {

    private final MessageProducer messageProducer;

    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> send(@RequestBody Map<String, Object> payload) {
        String messageId = UUID.randomUUID().toString();
        String channelTypeStr = (String) payload.getOrDefault("channelType", "SMS");
        ChannelType channelType = ChannelType.valueOf(channelTypeStr.toUpperCase());

        BizTalkMessage message = BizTalkMessage.builder()
                .messageId(messageId)
                .channelType(channelType)
                .content((String) payload.get("content"))
                .receiver((String) payload.get("receiver"))
                .templateCode((String) payload.get("templateCode"))
                .build();

        log.info("Request to send message - MessageId: {}, Channel: {}", messageId, channelType);
        
        messageProducer.send(message);

        return ResponseEntity.ok(Map.of(
                "messageId", messageId,
                "status", "ACCEPTED"
        ));
    }
}
