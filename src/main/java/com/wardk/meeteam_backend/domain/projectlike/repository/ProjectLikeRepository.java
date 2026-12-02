package com.wardk.meeteam_backend.domain.projectlike.repository;

import com.wardk.meeteam_backend.domain.projectlike.entity.ProjectLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface ProjectLikeRepository extends JpaRepository<ProjectLike, Long> {

    /**
     * 좋아요 단건 삭제 (벌크 쿼리).
     *
     * <p>파생(derived) 삭제가 아닌 벌크 DELETE를 사용해 실제 영향받은 행 수를 반환합니다.
     * 동시 취소 요청 시 한쪽만 1을 받으므로 카운트 중복 감소를 방지합니다.</p>
     */
    @Modifying
    @Query("delete from ProjectLike pl where pl.member.id = :memberId and pl.project.id = :projectId")
    int deleteByMemberIdAndProjectId(@Param("memberId") Long memberId, @Param("projectId") Long projectId);

    Integer countByProjectId(Long projectId);

    boolean existsByMemberIdAndProjectId(Long memberId, Long projectId);

    /**
     * 특정 회원이 좋아요한 프로젝트 ID 목록을 한 번에 조회 (N + 1 방지용 배치 쿼리)
     */
    @Query("SELECT pl.project.id FROM ProjectLike pl WHERE pl.member.id = :memberId AND pl.project.id IN :projectIds")
    Set<Long> findLikedProjectIds(@Param("memberId") Long memberId, @Param("projectIds") List<Long> projectIds);

    /**
     * 특정 회원의 모든 좋아요 삭제
     */
    void deleteByMemberId(Long memberId);
}
