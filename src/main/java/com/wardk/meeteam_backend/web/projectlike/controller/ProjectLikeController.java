package com.wardk.meeteam_backend.web.projectlike.controller;

import com.wardk.meeteam_backend.domain.projectlike.service.ProjectLikeService;
import com.wardk.meeteam_backend.web.auth.dto.CustomSecurityUserDetails;
import com.wardk.meeteam_backend.global.response.SuccessResponse;
import com.wardk.meeteam_backend.web.projectlike.dto.response.LikeStatusResponse;
import com.wardk.meeteam_backend.web.projectlike.dto.response.ProjectLikeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 프로젝트 좋아요(Like) API 컨트롤러.
 *
 * <p>좋아요 추가와 취소는 별도 API로 분리되어 있으며, 모두 <b>멱등(idempotent)</b>하게 동작합니다.
 * 중복 클릭(따닥) 등으로 같은 요청이 반복되어도 에러 없이 현재 상태를 반환합니다.
 * 동시성 제어는 원자적 카운트 증감 쿼리와 (member_id, project_id) 유니크 제약으로 보장됩니다.</p>
 *
 * @see com.wardk.meeteam_backend.domain.projectlike.service.ProjectLikeService
 */
@Tag(name = "Project Like", description = "프로젝트 좋아요 API")
@RestController
@RequiredArgsConstructor
public class ProjectLikeController {

    private final ProjectLikeService projectLikeService;


    @Operation(summary = "좋아요 추가", description = "프로젝트에 좋아요를 추가합니다. 이미 좋아요 상태면 현재 상태를 그대로 반환합니다(멱등).")
    @PostMapping("/api/v1/project/like/{projectId}")
    public SuccessResponse<ProjectLikeResponse> addLike(
            @PathVariable Long projectId,
            @AuthenticationPrincipal CustomSecurityUserDetails userDetails
    ) {
        return SuccessResponse.onSuccess(projectLikeService.like(projectId, userDetails.getMemberId()));
    }


    @Operation(summary = "좋아요 취소", description = "프로젝트 좋아요를 취소합니다. 좋아요가 없는 상태면 현재 상태를 그대로 반환합니다(멱등).")
    @DeleteMapping("/api/v1/project/like/{projectId}")
    public SuccessResponse<ProjectLikeResponse> cancelLike(
            @PathVariable Long projectId,
            @AuthenticationPrincipal CustomSecurityUserDetails userDetails
    ) {
        return SuccessResponse.onSuccess(projectLikeService.unlike(projectId, userDetails.getMemberId()));
    }


    @Operation(summary = "좋아요 상태 조회", description = "프로젝트에 대한 좋아요 여부를 조회합니다.")
    @GetMapping("/api/v1/project/like/{projectId}")
    public SuccessResponse<LikeStatusResponse> likeStatus(
            @PathVariable Long projectId,
            @AuthenticationPrincipal CustomSecurityUserDetails userDetails) {

        return SuccessResponse.onSuccess(projectLikeService.status(userDetails.getMemberId(), projectId));
    }
}
