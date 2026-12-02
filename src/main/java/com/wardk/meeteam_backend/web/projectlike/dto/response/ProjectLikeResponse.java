package com.wardk.meeteam_backend.web.projectlike.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 프로젝트 좋아요 추가/취소 응답 DTO.
 */
@Schema(description = "프로젝트 좋아요 추가/취소 응답")
public record ProjectLikeResponse(

        @Schema(description = "프로젝트 ID", example = "123")
        Long projectId,

        @Schema(description = "사용자가 현재 좋아요를 누른 상태인지 여부 (true: 좋아요 ON, false: 좋아요 OFF)", example = "true")
        boolean liked,

        @Schema(description = "현재 집계된 좋아요 수", example = "12")
        int likeCount
) {

    public static ProjectLikeResponse of(Long projectId, boolean liked, int likeCount) {
        return new ProjectLikeResponse(projectId, liked, likeCount);
    }
}
