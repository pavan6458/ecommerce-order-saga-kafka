package com.ecommerce.notification.domain;

public enum NotificationChannel {

    SMS,
    EMAIL,
    PUSH;

    public static final int MAX_LENGTH = 5;
}
