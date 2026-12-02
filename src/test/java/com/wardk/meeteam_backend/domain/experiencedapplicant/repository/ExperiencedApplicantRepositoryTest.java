package com.wardk.meeteam_backend.domain.experiencedapplicant.repository;

import com.wardk.meeteam_backend.domain.application.entity.ApplicationStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql("/sql/experienced-applicant-data.sql")
@DisplayName("ExperiencedApplicantRepository 슬라이스 테스트")
class ExperiencedApplicantRepositoryTest {

    // 시드 데이터(experienced-applicant-data.sql) 기반 상수
    private static final long TARGET_PROJECT_ID = 100L;
    private static final int MIN_PROJECT_COUNT = 18;
    private static final long INCLUDED_SENIOR_MEMBER_ID = 2L;
    private static final long INCLUDED_BOUNDARY_MEMBER_ID = 4L;

    @Autowired
    private ExperiencedApplicantRepository experiencedApplicantRepository;

    @Nested
    @DisplayName("findExperiencedApplicants 메서드는")
    class FindExperiencedApplicants {

        @Test
        @DisplayName("PENDING + 미삭제 회원 + 기준 이상 project_count 지원서만 반환한다")
        void returns_only_pending_active_applicants_meeting_min_project_count() {
            // when
            List<ExperiencedApplicantProjection> result =
                    experiencedApplicantRepository.findExperiencedApplicants(TARGET_PROJECT_ID, MIN_PROJECT_COUNT);

            // then: 기준 미달(m3), 탈퇴(m5), ACCEPTED, 다른 프로젝트는 모두 제외된다
            assertThat(result)
                    .extracting(ExperiencedApplicantProjection::getMemberId)
                    .containsExactlyInAnyOrder(INCLUDED_SENIOR_MEMBER_ID, INCLUDED_BOUNDARY_MEMBER_ID);

            assertThat(result).allSatisfy(applicant -> {
                assertThat(applicant.getStatus()).isEqualTo(ApplicationStatus.PENDING.name());
                assertThat(applicant.getProjectCount()).isGreaterThanOrEqualTo(MIN_PROJECT_COUNT);
            });
        }
    }
}