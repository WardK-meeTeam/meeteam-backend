package com.wardk.meeteam_backend.unit.projectmember.service;

import com.wardk.meeteam_backend.domain.job.entity.JobPosition;
import com.wardk.meeteam_backend.domain.member.entity.Member;
import com.wardk.meeteam_backend.domain.member.repository.MemberRepository;
import com.wardk.meeteam_backend.domain.project.entity.Project;
import com.wardk.meeteam_backend.domain.project.repository.ProjectRepository;
import com.wardk.meeteam_backend.domain.projectmember.entity.ProjectMember;
import com.wardk.meeteam_backend.domain.projectmember.repository.ProjectMemberRepository;
import com.wardk.meeteam_backend.domain.projectmember.service.ProjectMemberServiceImpl;
import com.wardk.meeteam_backend.fixture.MemberFixture;
import com.wardk.meeteam_backend.fixture.ProjectFixture;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

/**
 * ProjectMemberService 단위 테스트 (테스트 더블 활용 예시).
 *
 * <p>실제 DB 대신 레포지토리를 Mockito로 대체하여 서비스 로직만 격리해 검증한다.
 * <ul>
 *     <li><b>Stub</b> : {@code given(...).willReturn(...)} - 협력 객체가 정해진 값을 반환하도록 설정</li>
 *     <li><b>Mock</b> : {@code then(...).should()} - 협력 객체와의 상호작용(호출 여부)을 검증</li>
 *     <li><b>Dummy</b> : 전달만 되고 호출되지 않는 {@code mock(JobPosition.class)}</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectMemberService 단위 테스트")
class ProjectMemberServiceTest {

    private static final Long PROJECT_ID = 1L;
    private static final Long MEMBER_ID = 10L;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @InjectMocks
    private ProjectMemberServiceImpl projectMemberService;

    @Nested
    @DisplayName("addCreator 메서드는")
    class AddCreator {

        @Test
        @DisplayName("정상 입력이면 프로젝트에 리더 멤버를 추가하고 저장한다")
        void adds_creator_and_saves() {
            // given - Stub: 레포지토리가 정해진 값을 반환하도록 설정
            Member creator = MemberFixture.withName("리더");
            Project project = ProjectFixture.defaultProject(creator);
            JobPosition jobPosition = mock(JobPosition.class); // Dummy

            // Stubbing
            given(projectRepository.findActiveById(PROJECT_ID)).willReturn(Optional.of(project));
            given(memberRepository.findById(MEMBER_ID)).willReturn(Optional.of(creator));
            given(projectMemberRepository.existsByProjectIdAndMemberId(PROJECT_ID, MEMBER_ID)).willReturn(false);

            // when
            projectMemberService.addCreator(PROJECT_ID, MEMBER_ID, jobPosition);

            // then - Mock: 저장 상호작용 검증 + 도메인 상태 검증
            then(projectMemberRepository).should().save(any(ProjectMember.class));
            assertThat(project.getMemberCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("이미 멤버이면 PROJECT_MEMBER_ALREADY_EXISTS 예외를 던지고 저장하지 않는다")
        void throws_when_already_member() {
            // given
            Member creator = MemberFixture.withName("리더");
            Project project = ProjectFixture.defaultProject(creator);
            JobPosition jobPosition = mock(JobPosition.class);

            given(projectRepository.findActiveById(PROJECT_ID)).willReturn(Optional.of(project));
            given(memberRepository.findById(MEMBER_ID)).willReturn(Optional.of(creator));
            given(projectMemberRepository.existsByProjectIdAndMemberId(PROJECT_ID, MEMBER_ID)).willReturn(true);

            // when & then
            assertThatThrownBy(() -> projectMemberService.addCreator(PROJECT_ID, MEMBER_ID, jobPosition))
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PROJECT_MEMBER_ALREADY_EXISTS);

            then(projectMemberRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("프로젝트가 없으면 PROJECT_NOT_FOUND 예외를 던진다")
        void throws_when_project_not_found() {
            // given - Stub: 빈 결과 반환
            JobPosition jobPosition = mock(JobPosition.class);
            given(projectRepository.findActiveById(PROJECT_ID)).willReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> projectMemberService.addCreator(PROJECT_ID, MEMBER_ID, jobPosition))
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PROJECT_NOT_FOUND);
        }

        @Test
        @DisplayName("회원이 없으면 MEMBER_NOT_FOUND 예외를 던진다")
        void throws_when_member_not_found() {
            // given
            Member creator = MemberFixture.withName("리더");
            Project project = ProjectFixture.defaultProject(creator);
            JobPosition jobPosition = mock(JobPosition.class);

            given(projectRepository.findActiveById(PROJECT_ID)).willReturn(Optional.of(project));
            given(memberRepository.findById(MEMBER_ID)).willReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> projectMemberService.addCreator(PROJECT_ID, MEMBER_ID, jobPosition))
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.MEMBER_NOT_FOUND);
        }
    }
}