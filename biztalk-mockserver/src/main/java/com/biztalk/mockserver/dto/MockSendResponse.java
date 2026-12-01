package com.biztalk.mockserver.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MockSendResponse {
    private String messageId;
    private String status;
    private String errorCode;
    private String errorMessage;
}
