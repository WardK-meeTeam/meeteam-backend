package com.wardk.meeteam_backend.web.experiencedapplicant.dto.response;

import com.wardk.meeteam_backend.domain.application.entity.ApplicationStatus;
import com.wardk.meeteam_backend.domain.experiencedapplicant.repository.ExperiencedApplicantProjection;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 경험 필터 지원자 조회 응답 DTO.
 */
@Schema(description = "경험 필터 지원자 응답")
public record ExperiencedApplicantResponse(
        @Schema(description = "지원서 ID")
        Long applicationId,

        @Schema(description = "지원 일시")
        LocalDateTime createdAt,

        @Schema(description = "지원 상태")
        ApplicationStatus status,

        @Schema(description = "지원자 회원 ID")
        Long memberId,

        @Schema(description = "지원자 실명")
        String realName,

        @Schema(description = "지원자의 참여 프로젝트 수")
        int projectCount
) {
    /**
     * 네이티브 쿼리 프로젝션을 응답 DTO로 변환한다.
     */
    public static ExperiencedApplicantResponse from(ExperiencedApplicantProjection projection) {
        return new ExperiencedApplicantResponse(
                projection.getApplicationId(),
                projection.getCreatedAt(),
                ApplicationStatus.valueOf(projection.getStatus()),
                projection.getMemberId(),
                projection.getRealName(),
                projection.getProjectCount()
        );
    }
}