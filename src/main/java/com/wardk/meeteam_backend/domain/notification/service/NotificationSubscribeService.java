package com.wardk.meeteam_backend.domain.notification.service;


import com.wardk.meeteam_backend.domain.member.entity.Member;
import com.wardk.meeteam_backend.domain.member.repository.MemberRepository;
import com.wardk.meeteam_backend.domain.notification.entity.Notification;
import com.wardk.meeteam_backend.domain.notification.repository.EmitterRepository;
import com.wardk.meeteam_backend.domain.notification.repository.NotificationRepository;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import com.wardk.meeteam_backend.web.notification.SseEnvelope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

import static org.springframework.util.StringUtils.hasText;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationSubscribeService {

    private static final long DEFAULT_TIMEOUT = 60L * 60L * 1000L; // 1h

    /**
     * 재연결 replay 시 한 번에 재전송할 최대 알림 수.
     * 아주 오래된 Last-Event-ID로 재연결해도 대량 전송이 일어나지 않도록 상한을 둔다.
     */
    private static final int REPLAY_MAX_COUNT = 100;

    private final NotificationRepository notificationRepository;
    private final EmitterRepository emitterRepository;
    private final MemberRepository memberRepository;
    private final SseEmitterSender emitterSender;
    private final SseEnvelopeFactory envelopeFactory;

    // ====== 구독 ======
    // emitter 를 client 에게 반환 ( 서버로 부터 이벤트를 client 가 받을 수 있게 된다.)

    public SseEmitter subscribe(String email, String lastEventId) {

        // 소프트 삭제(deletedAt) 회원이 같은 이메일로 남아있을 수 있어(uk: email+deleted_at),
        // 활성 회원만 조회해야 NonUniqueResultException(2 results)이 발생하지 않는다. (로그인과 동일 기준)
        Member member = memberRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow( () -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        Long memberId = member.getId();

        SseEmitter emitter = new SseEmitter(DEFAULT_TIMEOUT); // 1시간 타임아웃으로 SSE 생성

        // 저장 및 수명 관리
        String emitterId = makeEmitterId(memberId); // "{memberId}_{UUID}"
        emitterRepository.save(emitterId, emitter); // 메모리에 emitter 등록

        //즉시 실행이 아니라 미래에 발생할 이벤트에 대비한 예약 실행 (바로 실행되는게 아니라 미리 등록해 놓는것이다.)
        emitter.onCompletion(() -> emitterRepository.deleteById(emitterId)); // 정상 종료 시 정리
        emitter.onTimeout(() -> emitterRepository.deleteById(emitterId)); // 타임아웃 시 정리
        emitter.onError(e -> emitterRepository.deleteById(emitterId)); // 에러 시 정리

        // 1) 연결 확인용 더미 이벤트(503 방지)
        sendPing(emitterId, emitter);


        // ── 재연결: Last-Event-ID(마지막 수신 알림 PK) 이후의 알림을 DB에서 조회해 재전송
        if (hasText(lastEventId)) {
            Long lastNotificationId = parseNotificationId(lastEventId);
            if (lastNotificationId != null) {
                replayMissedNotifications(emitterId, emitter, memberId, lastNotificationId);
            } else {
                log.warn("Skip replay due to non-numeric Last-Event-ID: {}", lastEventId);
            }
        }

        return emitter;
    }


    // emitterId 구조: "{memberId}_{UUID}". 순서가 필요 없으므로 충돌만 차단되면 된다.
    // prefix 매칭(findAllEmitterStartWithByMemberId)을 위해 "{memberId}_" 형식을 유지한다.
    private String makeEmitterId(Long memberId) {
        return memberId + "_" + UUID.randomUUID();
    }

    private void sendPing(String emitterId, SseEmitter emitter) {
        emitterSender.send(emitterId, emitter, SseEmitter.event()
                .name("PING")
                .data("connected"));
    }

    /**
     * 놓친 알림을 DB에서 조회해 재전송한다.
     * 알림은 발행 시점에 이미 DB에 저장되어 있으므로(영구 저장소가 곧 replay 소스),
     * 별도의 이벤트 캐시 없이 PK 범위 조회만으로 누락분을 복구할 수 있다.
     */
    private void replayMissedNotifications(String emitterId, SseEmitter emitter,
                                           Long memberId, Long lastNotificationId) {
        List<Notification> missed = notificationRepository.findMissedAfterId(
                memberId, lastNotificationId, PageRequest.of(0, REPLAY_MAX_COUNT));

        missed.forEach(notification -> sendReplay(emitterId, emitter, notification));
    }

    /**
     * 알림 하나를 SSE 이벤트로 재전송한다.
     * 단일 알림의 문제가 구독(연결) 전체를 깨뜨리지 않도록 방어적으로 처리한다.
     */
    private void sendReplay(String emitterId, SseEmitter emitter, Notification notification) {
        try {
            SseEnvelope<Object> envelope = envelopeFactory.create(notification);
            emitterSender.send(emitterId, emitter,
                    String.valueOf(notification.getId()), notification.getType().name(), envelope);
        } catch (Exception e) {
            log.warn("Skip replay for notification {} - error: {}", notification.getId(), e.getMessage());
        }
    }

    /**
     * Last-Event-ID(= Notification PK, 숫자)를 파싱한다.
     * 형식이 올바르지 않으면 null을 반환해 replay를 건너뛴다.
     */
    private Long parseNotificationId(String lastEventId) {
        try {
            return Long.parseLong(lastEventId.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}