package com.biztalk.mockserver.controller;

import com.biztalk.mockserver.dto.MockSendRequest;
import com.biztalk.mockserver.dto.MockSendResponse;
import com.biztalk.mockserver.service.MockExternalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/mock/v1")
@RequiredArgsConstructor
public class MockChannelController {

    private final MockExternalService mockExternalService;

    @PostMapping("/{channelType}/send")
    public ResponseEntity<MockSendResponse> send(
            @PathVariable String channelType,
            @RequestBody MockSendRequest request,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long delay,
            @RequestHeader(value = "X-Mock-Status", required = false) Integer headerStatus,
            @RequestHeader(value = "X-Mock-Delay", required = false) Long headerDelay) {
        
        log.info("Mock send request received - Channel: {}, Request: {}", channelType, request);

        // 우선순위: 쿼리 파라미터 > 헤더 > 기본값(null)
        Integer targetStatus = (status != null) ? status : headerStatus;
        Long targetDelay = (delay != null) ? delay : headerDelay;

        return mockExternalService.simulateResponse(targetStatus, targetDelay);
    }
}
