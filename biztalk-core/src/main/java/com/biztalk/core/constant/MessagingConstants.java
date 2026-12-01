package com.biztalk.core.constant;

public class MessagingConstants {
    // Topics
    public static final String TOPIC_ALIMTALK = "biztalk.alimtalk.send";
    public static final String TOPIC_PUSH = "biztalk.push.send";
    public static final String TOPIC_SMS = "biztalk.sms.send";
    public static final String TOPIC_LMS = "biztalk.lms.send";

    // Error Topics
    public static final String TOPIC_ERROR_RETRY = "biztalk.error.retry";
    public static final String TOPIC_ERROR_DEAD = "biztalk.error.dead";

    // Common Constants
    public static final String HEADER_MESSAGE_ID = "x-biztalk-message-id";
    public static final String HEADER_CHANNEL_TYPE = "x-biztalk-channel-type";
}
