package com.wardk.meeteam_backend.domain.notification.repository;

import com.wardk.meeteam_backend.domain.notification.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
                select n from Notification n
                left join fetch n.receiver m
                left join fetch n.project p
                where m.id = :memberId
                order by n.createdAt desc
            """)
    Slice<Notification> findByMemberId(Long memberId, Pageable pageable);


    @Modifying(clearAutomatically = true)
    @Query("update Notification n set n.isRead = true where n.receiver.id = :memberId")
    void bulkIsRead(@Param("memberId") Long memberId);

    // 추후에 복합 인덱스 고려 요소 !!
    @Query("select count(*) from Notification n where n.receiver.id = :memberId and n.isRead = false")
    int findUnreadCount(@Param("memberId") Long memberId);

    /**
     * SSE 전송용 단건 조회 (payload 생성에 필요한 project를 함께 로딩)
     */
    @Query("""
                select n from Notification n
                left join fetch n.project
                where n.id = :id
            """)
    Optional<Notification> findWithProjectById(@Param("id") Long id);

    /**
     * SSE 재연결 replay용 조회.
     * Last-Event-ID(= 마지막으로 수신한 Notification PK) 이후의 알림을 PK 오름차순으로 반환한다.
     * 아주 오래된 Last-Event-ID로 인한 대량 재전송을 막기 위해 Pageable로 상한을 둔다.
     */
    @Query("""
                select n from Notification n
                left join fetch n.project
                where n.receiver.id = :receiverId and n.id > :lastNotificationId
                order by n.id asc
            """)
    List<Notification> findMissedAfterId(@Param("receiverId") Long receiverId,
                                         @Param("lastNotificationId") Long lastNotificationId,
                                         Pageable pageable);

    /**
     * 특정 회원의 모든 알림 삭제
     */
    void deleteByReceiverId(Long receiverId);

    /**
     * 특정 프로젝트의 모든 알림 삭제
     */
    void deleteByProjectId(Long projectId);
}
