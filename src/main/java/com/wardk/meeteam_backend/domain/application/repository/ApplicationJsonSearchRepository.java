package com.wardk.meeteam_backend.domain.application.repository;

import com.wardk.meeteam_backend.web.application.dto.request.ApplicationSearchRequest;

import java.util.List;

/**
 * JSON 저장 방식의 답변 필터 검색 (EAV 비교용).
 */
public interface ApplicationJsonSearchRepository {

    /**
     * 필터 조건을 모두(AND) 만족하는 대기중 지원서 ID 를 조회합니다.
     */
    List<Long> searchApplicationIds(Long projectId, List<ApplicationSearchRequest.FilterCondition> filters);
}