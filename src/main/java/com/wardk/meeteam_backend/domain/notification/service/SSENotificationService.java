package com.wardk.meeteam_backend.domain.notification.service;


import com.wardk.meeteam_backend.domain.notification.NotificationEvent;
import com.wardk.meeteam_backend.domain.notification.entity.Notification;
import com.wardk.meeteam_backend.domain.notification.repository.NotificationRepository;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import com.wardk.meeteam_backend.web.notification.SseEnvelope;
import com.wardk.meeteam_backend.web.notification.SsePublishMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SSE 기반 실시간 알림 서비스.
 *
 * 트랜잭션 및 비동기 처리 전략:
 * - 이 서비스는 @Async + @TransactionalEventListener(AFTER_COMMIT)로 호출됨
 * - 호출 시점에 알림(Notification)은 이미 DB에 저장·커밋된 상태
 * - 이벤트에 담긴 PK로 알림을 조회해 SSE 전송만 수행
 * - SSE 전송이 실패해도 DB에는 남아 있으므로, 클라이언트는 재연결 시
 *   Last-Event-ID(= Notification PK) 기반 DB replay로 누락분을 복구한다
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SSENotificationService {

    private final NotificationRepository notificationRepository;
    private final SseEnvelopeFactory envelopeFactory;
    private final SseEventPublisher ssePublisher;

    /**
     * 저장된 알림(PK 목록)을 조회해 SSE로 전송한다.
     * 개별 알림의 전송 실패가 나머지 알림 전송을 막지 않도록 격리한다.
     */
    @Transactional(readOnly = true)
    public void notify(NotificationEvent event) {
        for (Long notificationId : event.getNotificationIds()) {
            try {
                broadcast(notificationId);
            } catch (Exception e) {
                log.error("[알림] SSE 전송 실패 (DB 저장은 완료됨) - notificationId: {}, error: {}",
                        notificationId, e.getMessage());
            }
        }
    }

    private void broadcast(Long notificationId) {
        Notification notification = notificationRepository.findWithProjectById(notificationId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOTIFICATION_NOT_FOUND));

        SseEnvelope<Object> envelope = envelopeFactory.create(notification);

        // 멀티 인스턴스 전파: 직접 emitter에 쓰지 않고 채널에 발행한다.
        // 수신자 연결을 보유한 인스턴스가 구독을 통해 받아 전송한다(발행 인스턴스 자신 포함).
        // eventId = Notification PK → 클라이언트 Last-Event-ID replay의 기준값.
        ssePublisher.publish(SsePublishMessage.builder()
                .receiverId(notification.getReceiver().getId())
                .eventId(String.valueOf(notification.getId()))
                .envelope(envelope)
                .build());

        log.info("[알림] 전송 완료 - type: {}, receiver: {}, notificationId: {}",
                notification.getType(), notification.getReceiver().getId(), notification.getId());
    }
}