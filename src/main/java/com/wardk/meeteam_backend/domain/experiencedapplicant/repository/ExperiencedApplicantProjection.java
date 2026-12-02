package com.wardk.meeteam_backend.domain.experiencedapplicant.repository;

import java.time.LocalDateTime;

/**
 * 경험 필터 지원자 조회의 네이티브 쿼리 결과를 매핑하는 인터페이스 기반 프로젝션.
 *
 * <p>각 getter는 쿼리의 컬럼 별칭(applicationId, createdAt, ...)과 1:1로 대응된다.
 */
public interface ExperiencedApplicantProjection {

    Long getApplicationId();

    LocalDateTime getCreatedAt();

    String getStatus();

    Long getMemberId();

    String getRealName();

    int getProjectCount();
}