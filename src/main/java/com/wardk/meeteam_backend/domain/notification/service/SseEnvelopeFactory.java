package com.wardk.meeteam_backend.domain.notification.service;

import com.wardk.meeteam_backend.domain.member.entity.Member;
import com.wardk.meeteam_backend.domain.member.repository.MemberRepository;
import com.wardk.meeteam_backend.domain.notification.entity.Notification;
import com.wardk.meeteam_backend.web.notification.SseEnvelope;
import com.wardk.meeteam_backend.web.notification.context.NotificationContext;
import com.wardk.meeteam_backend.web.notification.factory.NotificationPayloadFactory;
import com.wardk.meeteam_backend.web.notification.payload.Payload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 저장된 Notification 엔티티로부터 SSE 전송용 {@link SseEnvelope}을 생성한다.
 *
 * <p>실시간 전송(SSENotificationService)과 재연결 replay(NotificationSubscribeService)가
 * 같은 경로로 payload를 만들도록 공통화한 컴포넌트. 덕분에 별도의 이벤트 캐시 없이
 * DB의 Notification만으로 언제든 동일한 SSE 이벤트를 재구성할 수 있다.</p>
 */
@Component
@RequiredArgsConstructor
public class SseEnvelopeFactory {

    private final MemberRepository memberRepository;
    private final NotificationPayloadFactory payloadFactory;

    public SseEnvelope<Object> create(Notification notification) {
        NotificationContext context = NotificationContext.from(notification, resolveActorName(notification));
        Payload payload = payloadFactory.create(notification.getType(), context);

        return SseEnvelope.builder()
                .type(notification.getType())
                .data(payload)
                .createdAt(notification.getCreatedAt())
                .build();
    }

    /**
     * actor 이름은 일부 payload(PROJECT_APPLY)에만 쓰인다.
     * 탈퇴 등으로 조회에 실패해도 알림 전송 자체를 막지 않도록 null로 둔다.
     */
    private String resolveActorName(Notification notification) {
        if (notification.getActorId() == null || !notification.getType().requiresActor()) {
            return null;
        }
        return memberRepository.findById(notification.getActorId())
                .map(Member::getRealName)
                .orElse(null);
    }
}