package com.biztalk.mockserver.service;

import com.biztalk.mockserver.dto.MockSendResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class MockExternalService {

    public ResponseEntity<MockSendResponse> simulateResponse(Integer status, Long delay) {
        if (delay != null && delay > 0) {
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        HttpStatus httpStatus = HttpStatus.resolve(status != null ? status : 200);
        if (httpStatus == null) httpStatus = HttpStatus.OK;

        MockSendResponse response = MockSendResponse.builder()
                .messageId(UUID.randomUUID().toString())
                .status(httpStatus.is2xxSuccessful() ? "SUCCESS" : "FAIL")
                .errorCode(httpStatus.is2xxSuccessful() ? null : String.valueOf(httpStatus.value()))
                .errorMessage(httpStatus.is2xxSuccessful() ? null : httpStatus.getReasonPhrase())
                .build();

        return ResponseEntity.status(httpStatus).body(response);
    }
}
