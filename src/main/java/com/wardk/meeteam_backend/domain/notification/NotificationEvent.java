package com.wardk.meeteam_backend.domain.notification;


import com.wardk.meeteam_backend.domain.notification.entity.Notification;
import lombok.Getter;

import java.util.List;

/**
 * "DB에 저장된 알림을 SSE로 전송하라"는 이벤트.
 *
 * <p>전송에 필요한 데이터(수신자, 타입, 프로젝트 등)는 이벤트에 싣지 않고,
 * 수신 측({@code SSENotificationService})이 PK로 Notification을 조회해 사용한다.
 * 이 PK는 SSE eventId로 그대로 내려가며, 클라이언트 재연결 시 Last-Event-ID 기반
 * DB replay의 기준값이 된다.</p>
 */
@Getter
public class NotificationEvent {

    private final List<Long> notificationIds;

    public NotificationEvent(List<Long> notificationIds) {
        this.notificationIds = notificationIds;
    }

    public static NotificationEvent of(Notification notification) {
        return new NotificationEvent(List.of(notification.getId()));
    }

    public static NotificationEvent of(List<Notification> notifications) {
        return new NotificationEvent(notifications.stream().map(Notification::getId).toList());
    }
}