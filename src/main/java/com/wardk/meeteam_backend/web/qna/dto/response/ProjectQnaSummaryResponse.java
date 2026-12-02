package com.wardk.meeteam_backend.web.qna.dto.response;

import com.wardk.meeteam_backend.domain.project.entity.Project;
import com.wardk.meeteam_backend.domain.project.entity.Recruitment;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 프로젝트 Q&A 요약 응답 DTO.
 * 프로젝트 기본 정보와 질문/댓글(답변) 개수를 함께 제공합니다.
 */
@Schema(description = "프로젝트 Q&A 요약 응답")
public record ProjectQnaSummaryResponse(
        @Schema(description = "프로젝트 ID")
        Long projectId,

        @Schema(description = "프로젝트 이름", example = "MeeTeam")
        String projectName,

        @Schema(description = "프로젝트 이미지 URL")
        String imageUrl,

        @Schema(description = "모집 상태")
        Recruitment recruitmentStatus,

        @Schema(description = "질문 수")
        long questionCount,

        @Schema(description = "댓글(답변) 수")
        long answerCount
) {
    /**
     * Project 엔티티와 개수 조회 결과를 응답 DTO로 변환합니다.
     */
    public static ProjectQnaSummaryResponse of(Project project, long questionCount, long answerCount) {
        return new ProjectQnaSummaryResponse(
                project.getId(),
                project.getName(),
                project.getImageUrl(),
                project.getRecruitmentStatus(),
                questionCount,
                answerCount
        );
    }
}
