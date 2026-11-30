package com.biztalk.core.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizTalkMessage {
    private String messageId;
    private String userId;
    private ChannelType channelType;
    private String receiver;
    private String content;
    private String templateCode;
    private int retryCount;
    private LocalDateTime createdAt;
}
