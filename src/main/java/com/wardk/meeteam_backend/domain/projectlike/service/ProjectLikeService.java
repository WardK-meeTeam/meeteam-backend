package com.wardk.meeteam_backend.domain.projectlike.service;

import com.wardk.meeteam_backend.domain.project.repository.ProjectRepository;
import com.wardk.meeteam_backend.domain.projectlike.repository.ProjectLikeRepository;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import com.wardk.meeteam_backend.web.projectlike.dto.response.LikeStatusResponse;
import com.wardk.meeteam_backend.web.projectlike.dto.response.ProjectLikeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 프로젝트 좋아요 서비스.
 *
 * <p>좋아요 추가/취소는 <b>멱등(idempotent)</b>하게 동작합니다.
 * 이미 좋아요 상태에서 추가를 요청하거나, 좋아요가 없는 상태에서 취소를 요청해도
 * 에러 없이 현재 상태를 그대로 반환합니다.</p>
 *
 * <h2>동시성 제어 — 락 없는 원자적 처리</h2>
 * <ul>
 *   <li><b>카운트 증감</b> — {@code UPDATE like_count = like_count ± 1} 원자 쿼리로 Lost Update를 방지합니다.</li>
 *   <li><b>중복 삽입</b> — (member_id, project_id) 유니크 제약이 승자를 결정합니다.
 *       동시 요청(따닥)에서 진 쪽은 제약 위반으로 트랜잭션이 통째로 롤백되지만,
 *       이긴 쪽이 이미 좋아요를 완료했으므로 성공과 동일한 응답을 반환합니다.</li>
 * </ul>
 *
 * <p>쓰기 트랜잭션은 {@link ProjectLikeWriter}에 위임하고, 이 서비스는 트랜잭션 경계
 * 밖에서 경합 예외를 멱등 응답으로 변환하는 역할을 맡습니다.</p>
 */
@Service
@RequiredArgsConstructor
public class ProjectLikeService {

    private final ProjectLikeWriter projectLikeWriter;
    private final ProjectLikeRepository projectLikeRepository;
    private final ProjectRepository projectRepository;

    /**
     * 프로젝트 좋아요 여부를 조회합니다.
     */
    @Transactional(readOnly = true)
    public LikeStatusResponse status(Long memberId, Long projectId) {

        boolean status = projectLikeRepository.existsByMemberIdAndProjectId(memberId, projectId);

        return new LikeStatusResponse(status);
    }

    /**
     * 프로젝트에 좋아요를 추가합니다. 이미 좋아요 상태면 아무 변경 없이 현재 상태를 반환합니다(멱등).
     */
    public ProjectLikeResponse like(Long projectId, Long memberId) {
        try {
            return projectLikeWriter.addLike(projectId, memberId);
        } catch (DataIntegrityViolationException e) {
            // 유니크 제약 위반 = 동시 요청(따닥)에서 다른 트랜잭션이 먼저 좋아요를 완료한 상황.
            // 좋아요 행이 실제로 존재하는지 확인해 다른 무결성 위반(FK 등)은 그대로 전파한다.
            if (!projectLikeRepository.existsByMemberIdAndProjectId(memberId, projectId)) {
                throw e;
            }
            return ProjectLikeResponse.of(projectId, true, currentLikeCount(projectId));
        }
    }

    /**
     * 프로젝트 좋아요를 취소합니다. 좋아요가 없는 상태면 아무 변경 없이 현재 상태를 반환합니다(멱등).
     */
    public ProjectLikeResponse unlike(Long projectId, Long memberId) {
        return projectLikeWriter.cancelLike(projectId, memberId);
    }

    private int currentLikeCount(Long projectId) {
        return projectRepository.findLikeCountById(projectId)
                .orElseThrow(() -> new CustomException(ErrorCode.PROJECT_NOT_FOUND));
    }
}