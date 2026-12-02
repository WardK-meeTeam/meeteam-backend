package com.wardk.meeteam_backend.domain.notification.repository;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.function.BiConsumer;

/**
 * 현재 인스턴스가 보유한 SSE Emitter를 관리하는 저장소.
 *
 * <p>재연결 시 놓친 이벤트 복구는 별도 캐시 없이 DB의 Notification을
 * Last-Event-ID(= Notification PK) 기준으로 조회해 처리한다.
 * ({@code NotificationSubscribeService} 참고)</p>
 */
public interface EmitterRepository {


    SseEmitter save(String emitterId, SseEmitter sseEmitter);

    /**
     * 현재 인스턴스 메모리에 보관된 모든 Emitter를 순회한다 (하트비트 등에 사용).
     */
    void forEachEmitter(BiConsumer<String, SseEmitter> action);

    Map<String, SseEmitter> findAllEmitterStartWithByMemberId(String memberIdPrefix);

    void deleteById(String emitterId);

    void deleteAllEmitterStartWithId(String memberIdPrefix);
}