package com.biztalk.mockserver.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MockSendRequest {
    private String phoneNumber;
    private String message;
    private String templateCode;
}
