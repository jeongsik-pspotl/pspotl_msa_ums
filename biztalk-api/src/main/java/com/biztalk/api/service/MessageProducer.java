package com.biztalk.api.service;

import com.biztalk.core.domain.BizTalkMessage;

public interface MessageProducer {
    void send(BizTalkMessage message);
}
