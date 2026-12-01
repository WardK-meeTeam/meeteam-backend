package com.wardk.meeteam_backend.web.application.controller;

import com.wardk.meeteam_backend.domain.application.service.ApplicationJsonService;
import com.wardk.meeteam_backend.global.response.SuccessResponse;
import com.wardk.meeteam_backend.web.application.dto.request.ApplicationSearchRequest;
import com.wardk.meeteam_backend.web.application.dto.response.ApplicationSearchResponse;
import com.wardk.meeteam_backend.web.auth.dto.CustomSecurityUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 동적 지원서 답변 - JSON 저장 방식 API (EAV 비교용, 병렬 엔드포인트).
 * 기존 EAV 엔드포인트와 분리되어 동작합니다.
 */
@Tag(name = "동적 지원서 (JSON 방식)", description = "EAV 비교용 JSON 저장/검색 API")
@RestController
@RequiredArgsConstructor
public class ApplicationJsonController {

    private final ApplicationJsonService applicationJsonService;

    @Operation(summary = "[JSON] 지원서 답변 저장", description = "지원서 답변을 JSON 문서로 저장(upsert)합니다. (questionId -> 값)")
    @PostMapping("/api/v1/projects/{projectId}/applications/{applicationId}/answers-json")
    public SuccessResponse<Void> saveAnswers(
            @PathVariable Long projectId,
            @PathVariable Long applicationId,
            @RequestBody Map<Long, String> answers) {

        applicationJsonService.saveAnswers(projectId, applicationId, answers);

        return SuccessResponse.onSuccess(null);
    }

    @Operation(summary = "[JSON] 지원자 답변 필터 검색", description = "JSON 저장 방식으로 지원자를 필터 검색합니다. 한 행 JSON 에 조건을 거므로 self-join/EXISTS 가 없습니다.")
    @PostMapping("/api/v1/projects/{projectId}/applications/search-json")
    public SuccessResponse<List<ApplicationSearchResponse>> searchApplications(
            @PathVariable Long projectId,
            @RequestBody @Validated ApplicationSearchRequest request,
            @AuthenticationPrincipal CustomSecurityUserDetails userDetails) {

        List<ApplicationSearchResponse> response =
                applicationJsonService.search(projectId, userDetails.getUsername(), request);

        return SuccessResponse.onSuccess(response);
    }
}