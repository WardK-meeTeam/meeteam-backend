package com.wardk.meeteam_backend.domain.experiencedapplicant.repository;

import com.wardk.meeteam_backend.domain.application.entity.ProjectApplication;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 경험 필터 지원자 조회 전용 리포지토리.
 */
public interface ExperiencedApplicantRepository extends Repository<ProjectApplication, Long> {

    /**
     * 프로젝트의 PENDING 지원서 중, 탈퇴하지 않았고 참여 프로젝트 수가 기준 이상인 지원자를 조회한다.
     *
     * <p>이 SQL은 MySQL 옵티마이저 실험(데이터 편중 → 조인 순서 역전 → status 히스토그램 도입)으로
     * 확정된 쿼리다. 생성 SQL이 달라지면 옵티마이저의 조인 순서 선택이 깨지므로 수정하지 말 것.
     * (JPQL/QueryDSL 변환 금지, 옵티마이저 힌트 추가 금지)
     */
    @Query(value = """
            SELECT a.project_application_id AS applicationId,
                   a.created_at             AS createdAt,
                   a.status                 AS status,
                   m.member_id              AS memberId,
                   m.real_name              AS realName,
                   m.project_count          AS projectCount
            FROM project_member_application a
            JOIN member m ON m.member_id = a.member_id
            WHERE a.project_id = :projectId
              AND a.status = 'PENDING'
              AND m.deleted_at IS NULL
              AND m.project_count >= :minProjectCount
            """, nativeQuery = true)
    List<ExperiencedApplicantProjection> findExperiencedApplicants(
            @Param("projectId") Long projectId,
            @Param("minProjectCount") int minProjectCount);
}
