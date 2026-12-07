package com.biztalk.webhook.controller;

import com.biztalk.webhook.dto.WebhookPayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/webhook/v1")
public class WebhookController {

    @PostMapping("/callback")
    public ResponseEntity<Map<String, String>> callback(@RequestBody WebhookPayload payload) {
        log.info("Webhook received - MessageId: {}, Status: {}, Channel: {}", 
                payload.messageId(), payload.status(), payload.channel());
        
        if ("FAIL".equals(payload.status())) {
            log.warn("Message failed - ErrorCode: {}, ErrorMessage: {}", 
                    payload.errorCode(), payload.errorMessage());
        }

        // TODO: 수신 결과를 DB에 반영하거나, 알림 서비스 등으로 전달하는 로직 추가 예정
        
        return ResponseEntity.ok(Map.of("result", "ACCEPTED"));
    }
}
