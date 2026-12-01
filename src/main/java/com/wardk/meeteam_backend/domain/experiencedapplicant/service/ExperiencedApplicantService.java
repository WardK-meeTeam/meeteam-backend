package com.wardk.meeteam_backend.domain.experiencedapplicant.service;

import com.wardk.meeteam_backend.web.experiencedapplicant.dto.response.ExperiencedApplicantResponse;

import java.util.List;

/**
 * 경험 필터 지원자 조회 서비스.
 */
public interface ExperiencedApplicantService {

    /**
     * 프로젝트의 PENDING 지원서 중 참여 프로젝트 수가 기준 이상인 지원자 목록을 조회한다.
     *
     * @param projectId       조회 대상 프로젝트 ID
     * @param minProjectCount 포함 기준이 되는 최소 참여 프로젝트 수
     * @return 조건을 만족하는 지원자 목록
     */
    List<ExperiencedApplicantResponse> findExperiencedApplicants(Long projectId, int minProjectCount);
}