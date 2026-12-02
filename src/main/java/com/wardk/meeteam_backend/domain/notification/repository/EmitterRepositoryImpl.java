package com.wardk.meeteam_backend.domain.notification.repository;

import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * SSE Emitter를 관리하는 In-Memory Repository 구현체.
 *
 * <pre>
 * - ConcurrentHashMap으로 관리
 * - 서버 메모리에 저장되므로 서버 재시작 시 손실됨
 * - 멀티 인스턴스 환경에서는 각 서버가 자신의 연결만 관리
 *   (알림 전파는 Redis Pub/Sub, 누락 복구는 DB replay가 담당하므로
 *    emitter 자체는 휘발되어도 무방하다)
 * </pre>
 */
@Repository
public class EmitterRepositoryImpl implements EmitterRepository {

    /**
     * SSE Emitter 저장소 (In-Memory).
     *
     * Key: "{memberId}_{UUID}" (예: "5_3f9a1c2e-...")
     * Value: SseEmitter 객체
     *
     * 같은 사용자가 여러 탭/기기에서 접속하면 여러 Emitter가 저장됨.
     * 예: 사용자 5번이 3개의 탭을 열면 (UUID가 달라 충돌하지 않음):
     *   - "5_3f9a1c2e-..." → Emitter1
     *   - "5_7b2d4e8f-..." → Emitter2
     *   - "5_a1c3e5d7-..." → Emitter3
     */
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    /**
     * 새로운 SSE Emitter 저장.
     *
     * @param emitterId "{memberId}_{UUID}" 형식
     * @param sseEmitter 저장할 Emitter 객체
     */
    @Override
    public SseEmitter save(String emitterId, SseEmitter sseEmitter) {
        emitters.put(emitterId, sseEmitter);
        return sseEmitter;
    }

    /**
     * 특정 사용자의 모든 활성 Emitter 조회.
     *
     * 사용 예: 알림 전송 시 해당 사용자의 모든 탭/기기에 브로드캐스트
     *
     * @param memberIdPrefix 사용자 ID (예: "5")
     * @return 해당 사용자의 모든 Emitter (예: {"5_xxx": emitter1, "5_yyy": emitter2})
     */
    @Override
    public Map<String, SseEmitter> findAllEmitterStartWithByMemberId(String memberIdPrefix) {
        Map<String, SseEmitter> result = new ConcurrentHashMap<>();
        emitters.forEach((key, emitter) -> {
            // key가 "5_"로 시작하면 사용자 5번의 Emitter
            if (key.startsWith(memberIdPrefix + "_")) {
                result.put(key, emitter);
            }
        });
        return result;
    }

    @Override
    public void forEachEmitter(BiConsumer<String, SseEmitter> action) {
        emitters.forEach(action);
    }

    @Override
    public void deleteById(String emitterId) {
        emitters.remove(emitterId);
    }

    @Override
    public void deleteAllEmitterStartWithId(String memberIdPrefix) {
        emitters.keySet().removeIf(key -> key.startsWith(memberIdPrefix + "_"));
    }
}