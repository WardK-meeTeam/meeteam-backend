package com.wardk.meeteam_backend.web.experiencedapplicant.controller;

import com.wardk.meeteam_backend.domain.experiencedapplicant.service.ExperiencedApplicantService;
import com.wardk.meeteam_backend.global.response.SuccessResponse;
import com.wardk.meeteam_backend.web.experiencedapplicant.dto.response.ExperiencedApplicantResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 경험 필터 지원자 조회 API.
 */
@Tag(name = "경험 필터 지원자", description = "프로젝트 경험 수 기준으로 지원자를 필터링 조회하는 API")
@RestController
@RequiredArgsConstructor
@Validated
public class ExperiencedApplicantController {

    private static final String DEFAULT_MIN_PROJECT_COUNT = "18";
    private static final long MIN_PROJECT_COUNT_INCLUSIVE = 0L;
    private static final long MAX_PROJECT_COUNT_INCLUSIVE = 100L;

    private final ExperiencedApplicantService experiencedApplicantService;

    @Operation(
            summary = "경험 필터 지원자 목록 조회",
            description = "프로젝트의 PENDING 지원서 중 참여 프로젝트 수가 minProjectCount 이상인 지원자를 조회합니다."
    )
    @GetMapping("/api/projects/{projectId}/applications/experienced")
    public SuccessResponse<List<ExperiencedApplicantResponse>> getExperiencedApplicants(
            @PathVariable Long projectId,

            @Parameter(description = "포함 기준이 되는 최소 참여 프로젝트 수 (0~100)")
            @RequestParam(defaultValue = DEFAULT_MIN_PROJECT_COUNT)
            @Min(value = MIN_PROJECT_COUNT_INCLUSIVE, message = "최소 참여 프로젝트 수는 0 이상이어야 합니다.")
            @Max(value = MAX_PROJECT_COUNT_INCLUSIVE, message = "최소 참여 프로젝트 수는 100 이하여야 합니다.")
            int minProjectCount
    ) {
        List<ExperiencedApplicantResponse> applicants =
                experiencedApplicantService.findExperiencedApplicants(projectId, minProjectCount);

        return SuccessResponse.onSuccess(applicants);
    }
}