package com.wardk.meeteam_backend.global.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@EnableAsync
@EnableScheduling
@Configuration
public class AsyncConfig implements AsyncConfigurer {



    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(3);
        taskExecutor.setMaxPoolSize(10);
        taskExecutor.setQueueCapacity(50);
        taskExecutor.setThreadNamePrefix("async-thread-");
        taskExecutor.initialize();
        return taskExecutor;
    }

    /**
     * 프로젝트 누적 지원 수 증가 전용 executor.
     * <p>
     * UPDATE가 핫 프로젝트 행 X-lock에서 직렬화되므로 스레드를 늘려도 처리량이 늘지 않는다.
     * 큐는 수 초 분량의 버스트만 흡수하도록 잡는다 — 인메모리 큐라 크게 잡을수록
     * 서버 다운 시 유실 창과 카운터 지연만 커진다. 큐가 가득 차면 해당 건은 버린다
     * (카운터는 통계성 값이라 과부하 시 일부 유실을 허용). AbortPolicy를 쓰면
     * AFTER_COMMIT 제출 시점의 TaskRejectedException이 요청 스레드로 전파되어
     * 지원서는 저장됐는데 응답은 500이 되므로 예외 없이 드랍한다.
     */
    @Bean(name = "applicationCountExecutor")
    public Executor applicationCountExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("app-count-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        executor.initialize();
        return executor;
    }




    @Bean(name = "asyncTaskExecutor")
    public Executor asyncTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(0);
        executor.setMaxPoolSize(500);
        executor.setQueueCapacity(0);
        executor.setThreadNamePrefix("LlmTask-");
        executor.setKeepAliveSeconds(60);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();
        return executor;
    }
}
