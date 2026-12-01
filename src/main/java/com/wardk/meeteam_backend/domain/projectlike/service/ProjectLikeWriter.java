package com.wardk.meeteam_backend.domain.projectlike.service;

import com.wardk.meeteam_backend.domain.member.entity.Member;
import com.wardk.meeteam_backend.domain.member.repository.MemberRepository;
import com.wardk.meeteam_backend.domain.project.entity.Project;
import com.wardk.meeteam_backend.domain.project.repository.ProjectRepository;
import com.wardk.meeteam_backend.domain.projectlike.entity.ProjectLike;
import com.wardk.meeteam_backend.domain.projectlike.repository.ProjectLikeRepository;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import com.wardk.meeteam_backend.web.projectlike.dto.response.ProjectLikeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 프로젝트 좋아요 쓰기 트랜잭션 담당.
 *
 * <p>{@link ProjectLikeService}가 트랜잭션 경계 <b>밖에서</b> 유니크 제약 위반을
 * 잡을 수 있도록 쓰기 로직을 별도 빈으로 분리했습니다. 트랜잭션 안에서
 * {@code DataIntegrityViolationException}을 catch하면 rollback-only 마킹 때문에
 * 커밋 시점에 {@code UnexpectedRollbackException}이 발생합니다.</p>
 */
@Component
@RequiredArgsConstructor
public class ProjectLikeWriter {

    private final ProjectRepository projectRepository;
    private final ProjectLikeRepository projectLikeRepository;
    private final MemberRepository memberRepository;

    /**
     * 좋아요를 등록하고 카운트를 원자적으로 증가시킵니다.
     *
     * <p>이미 좋아요 상태면 변경 없이 현재 상태를 반환합니다(멱등).
     * 동시 요청(따닥) 경합 시 (member_id, project_id) 유니크 제약 위반으로
     * 트랜잭션이 롤백되며, 예외 처리는 호출자({@link ProjectLikeService})가 담당합니다.</p>
     */
    @Transactional
    public ProjectLikeResponse addLike(Long projectId, Long memberId) {

        Project project = projectRepository.findActiveById(projectId)
                .orElseThrow(() -> new CustomException(ErrorCode.PROJECT_NOT_FOUND));

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        if (projectLikeRepository.existsByMemberIdAndProjectId(memberId, projectId)) {
            return ProjectLikeResponse.of(projectId, true, currentLikeCount(projectId));
        }

        // IDENTITY 전략이라 save() 시점에 즉시 INSERT — 경합 시 여기서 유니크 제약 위반 발생
        projectLikeRepository.save(ProjectLike.create(member, project));
        projectRepository.increaseLikeCount(projectId);

        return ProjectLikeResponse.of(projectId, true, currentLikeCount(projectId));
    }

    /**
     * 좋아요를 취소하고 카운트를 원자적으로 감소시킵니다.
     *
     * <p>좋아요가 없는 상태면 변경 없이 현재 상태를 반환합니다(멱등).
     * 벌크 DELETE의 실제 영향 행 수가 1일 때만 감소시키므로
     * 동시 취소 요청에서도 카운트가 중복 감소하지 않습니다.</p>
     */
    @Transactional
    public ProjectLikeResponse cancelLike(Long projectId, Long memberId) {
        if (projectRepository.findActiveById(projectId).isEmpty()) {
            throw new CustomException(ErrorCode.PROJECT_NOT_FOUND);
        }

        int deletedCount = projectLikeRepository.deleteByMemberIdAndProjectId(memberId, projectId);
        if (deletedCount > 0) {
            projectRepository.decreaseLikeCount(projectId);
        }

        return ProjectLikeResponse.of(projectId, false, currentLikeCount(projectId));
    }

    private int currentLikeCount(Long projectId) {
        return projectRepository.findLikeCountById(projectId)
                .orElseThrow(() -> new CustomException(ErrorCode.PROJECT_NOT_FOUND));
    }
}