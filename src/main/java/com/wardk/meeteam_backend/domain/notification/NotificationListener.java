package com.wardk.meeteam_backend.domain.notification;

import com.wardk.meeteam_backend.domain.notification.service.SSENotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final SSENotificationService notificationService;


    /**
     * 트랜잭션 커밋 이후 발행된 NotificationEvent를 비동기로 수신하여 처리하는 메서드입니다.
     *
     * @param e 알림 이벤트 객체 (저장된 Notification PK 목록 포함)
     *
     * 알림 엔티티는 원본 트랜잭션에서 이미 저장·커밋된 상태이므로,
     * SSENotificationService가 PK로 조회하여 SSE 전송만 수행합니다.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(NotificationEvent e) {
        notificationService.notify(e);
    }
}