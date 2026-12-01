package com.wardk.meeteam_backend.domain.application.service;

import com.wardk.meeteam_backend.web.application.dto.request.ApplicationSearchRequest;
import com.wardk.meeteam_backend.web.application.dto.response.ApplicationSearchResponse;

import java.util.List;
import java.util.Map;

/**
 * 동적 지원서 답변 - JSON 저장 방식 서비스 (EAV 비교용).
 */
public interface ApplicationJsonService {

    /**
     * 지원서 답변을 JSON 문서로 저장(upsert)합니다. (questionId -&gt; 값)
     */
    void saveAnswers(Long projectId, Long applicationId, Map<Long, String> answers);

    /**
     * JSON 저장 방식으로 지원자를 필터 검색합니다. (리더 전용)
     */
    List<ApplicationSearchResponse> search(Long projectId, String requesterEmail, ApplicationSearchRequest request);
}