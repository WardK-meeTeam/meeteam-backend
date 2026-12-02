package com.wardk.meeteam_backend.unit.project.entity;

import com.wardk.meeteam_backend.domain.member.entity.Member;
import com.wardk.meeteam_backend.domain.project.entity.Project;
import com.wardk.meeteam_backend.domain.project.entity.Recruitment;
import com.wardk.meeteam_backend.fixture.MemberFixture;
import com.wardk.meeteam_backend.fixture.ProjectFixture;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Project 엔티티 행동 단위 테스트.
 *
 * <p>스프링 컨텍스트나 DB 없이 순수 도메인 규칙만 검증한다.
 */
@DisplayName("Project 엔티티 테스트")
class ProjectTest {

    private static final String OTHER_EMAIL = "stranger@sju.ac.kr";

    @Nested
    @DisplayName("isLeader 메서드는")
    class IsLeader {

        @Test
        @DisplayName("생성자의 이메일과 일치하면 true를 반환한다")
        void returns_true_when_creator_email_matches() {
            // given
            Project project = leaderProject();

            // when & then
            assertThat(project.isLeader(leaderEmail(project))).isTrue();
        }

        @Test
        @DisplayName("생성자의 이메일과 일치하지 않으면 false를 반환한다")
        void returns_false_when_creator_email_not_matches() {
            // given
            Project project = leaderProject();

            // when & then
            assertThat(project.isLeader(OTHER_EMAIL)).isFalse();
        }
    }

    @Nested
    @DisplayName("validateLeaderPermission 메서드는")
    class ValidateLeaderPermission {

        @Test
        @DisplayName("리더이면 예외를 던지지 않는다")
        void does_not_throw_when_leader() {
            // given
            Project project = leaderProject();

            // when & then
            assertThatCode(() -> project.validateLeaderPermission(leaderEmail(project)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("리더가 아니면 PROJECT_MEMBER_FORBIDDEN 예외를 던진다")
        void throws_when_not_leader() {
            // given
            Project project = leaderProject();

            // when & then
            assertThatThrownBy(() -> project.validateLeaderPermission(OTHER_EMAIL))
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PROJECT_MEMBER_FORBIDDEN);
        }
    }

    @Nested
    @DisplayName("모집 상태 조회는")
    class RecruitmentStatus {

        @Test
        @DisplayName("RECRUITING이면 모집중이고 수정 가능하다")
        void recruiting_is_editable() {
            // given
            Project project = projectWithStatus(Recruitment.RECRUITING);

            // when & then
            assertThat(project.isRecruiting()).isTrue();
            assertThat(project.isEditable()).isTrue();
        }

        @Test
        @DisplayName("SUSPENDED이면 수정할 수 없고 validateEditable이 예외를 던진다")
        void suspended_is_not_editable() {
            // given
            Project project = projectWithStatus(Recruitment.SUSPENDED);

            // when & then
            assertThat(project.isSuspended()).isTrue();
            assertThat(project.isEditable()).isFalse();
            assertThatThrownBy(project::validateEditable)
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PROJECT_EDIT_NOT_ALLOWED_SUSPENDED);
        }

        @Test
        @DisplayName("CLOSED이면 validateNotCompleted가 예외를 던진다")
        void closed_is_completed() {
            // given
            Project project = projectWithStatus(Recruitment.CLOSED);

            // when & then
            assertThat(project.isClosed()).isTrue();
            assertThatThrownBy(project::validateNotCompleted)
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PROJECT_ALREADY_COMPLETED);
        }
    }

    // ==================== Helper ====================

    private Project leaderProject() {
        Member creator = MemberFixture.withName("리더");
        return ProjectFixture.defaultProject(creator);
    }

    private Project projectWithStatus(Recruitment status) {
        Member creator = MemberFixture.withName("리더");
        return ProjectFixture.withRecruitment(status, creator, "테스트 프로젝트");
    }

    private String leaderEmail(Project project) {
        return project.getCreator().getEmail();
    }
}