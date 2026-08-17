package com.ecommerce.notification.domain;

public enum NotificationStatus {

    SENT,
    FAILED,
    SKIPPED;

    public static final int MAX_LENGTH = 10;
}
