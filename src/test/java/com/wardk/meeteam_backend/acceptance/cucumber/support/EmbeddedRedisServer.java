package com.wardk.meeteam_backend.acceptance.cucumber.support;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import redis.embedded.RedisServer;

/**
 * 인수 테스트용 임베디드 Redis 서버.
 *
 * <p>{@link com.wardk.meeteam_backend.global.auth.filter.JwtFilter}가 인증 요청마다
 * 토큰 블랙리스트 조회를 위해 Redis에 접근하므로, 테스트가 외부 Redis 없이도 동작하도록
 * 컨텍스트 기동 시점에 임베디드 Redis를 띄운다.
 *
 * <p>이미 동일 포트에 Redis가 떠 있는 경우(로컬 docker-compose 등)에는 기동에 실패하는데,
 * 이때는 기존 Redis를 그대로 사용하도록 예외를 무시하고 진행한다.
 */
@Slf4j
@Component
public class EmbeddedRedisServer {

    @Value("${spring.data.redis.port:6379}")
    private int port;

    private RedisServer redisServer;

    @PostConstruct
    public void start() {
        try {
            redisServer = new RedisServer(port);
            redisServer.start();
            log.info("임베디드 Redis 시작 (port={})", port);
        } catch (Exception e) {
            log.warn("임베디드 Redis 기동 실패 - 외부 Redis(port={})를 사용합니다: {}", port, e.getMessage());
            redisServer = null;
        }
    }

    @PreDestroy
    public void stop() {
        if (redisServer != null) {
            try {
                redisServer.stop();
                log.info("임베디드 Redis 종료");
            } catch (Exception e) {
                log.warn("임베디드 Redis 종료 실패: {}", e.getMessage());
            }
        }
    }
}
