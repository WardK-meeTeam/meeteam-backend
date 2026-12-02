package com.wardk.meeteam_backend.web.notification.context;

import com.wardk.meeteam_backend.domain.notification.entity.Notification;
import com.wardk.meeteam_backend.domain.project.entity.Project;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * 알림 Payload 생성에 필요한 컨텍스트 정보를 담는 클래스.
 * 엔티티 참조 대신 필요한 데이터만 포함하여 레이어 간 의존성을 낮춤.
 */
@Getter
@Builder
public class NotificationContext {

    // 기본 ID 정보
    private final Long receiverId;
    private final Long projectId;
    private final Long actorId;
    private final Long applicationId;

    // Payload 생성에 필요한 추가 데이터
    private final String projectName;
    private final String actorName;

    private final LocalDate occurredAt;

    /**
     * 저장된 Notification 엔티티로부터 컨텍스트 생성.
     *
     * <p>실시간 전송과 재연결 replay가 모두 이 메서드를 사용하므로,
     * 언제 만들어도 같은 알림이면 같은 payload가 나온다.
     * occurredAt은 알림 저장 시각(createdAt) 기준이다.</p>
     */
    public static NotificationContext from(Notification notification, String actorName) {
        Project project = notification.getProject();
        return NotificationContext.builder()
                .receiverId(notification.getReceiver().getId())
                .projectId(project != null ? project.getId() : null)
                .actorId(notification.getActorId())
                .applicationId(notification.getApplicationId())
                .projectName(project != null ? project.getName() : null)
                .actorName(actorName)
                .occurredAt(notification.getCreatedAt() != null
                        ? notification.getCreatedAt().toLocalDate()
                        : LocalDate.now())
                .build();
    }
}