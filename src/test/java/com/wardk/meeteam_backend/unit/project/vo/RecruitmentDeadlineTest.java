package com.wardk.meeteam_backend.unit.project.vo;

import com.wardk.meeteam_backend.domain.project.entity.RecruitmentDeadlineType;
import com.wardk.meeteam_backend.domain.project.vo.RecruitmentDeadline;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 모집 마감 정책 값 객체(RecruitmentDeadline) 단위 테스트.
 *
 * <p>협력 객체가 없는 순수 도메인 규칙이므로 테스트 더블 없이 검증한다.
 */
@DisplayName("RecruitmentDeadline 값 객체 테스트")
class RecruitmentDeadlineTest {

    @Nested
    @DisplayName("END_DATE(마감일 지정) 방식은")
    class EndDateType {

        @Test
        @DisplayName("미래 마감일이 있으면 정상 생성되고 마감일을 반환한다")
        void creates_with_future_end_date() {
            // given
            LocalDate endDate = LocalDate.now().plusDays(7);

            // when
            RecruitmentDeadline deadline = new RecruitmentDeadline(RecruitmentDeadlineType.END_DATE, endDate);

            // then
            assertThat(deadline.resolveEndDate()).isEqualTo(endDate);
        }

        @Test
        @DisplayName("마감일이 없으면 정책 예외를 던진다")
        void throws_when_end_date_is_null() {
            // when & then
            assertThatThrownBy(() -> new RecruitmentDeadline(RecruitmentDeadlineType.END_DATE, null))
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_RECRUITMENT_DEADLINE_POLICY);
        }

        @Test
        @DisplayName("마감일이 과거이면 날짜 예외를 던진다")
        void throws_when_end_date_is_past() {
            // given
            LocalDate past = LocalDate.now().minusDays(1);

            // when & then
            assertThatThrownBy(() -> new RecruitmentDeadline(RecruitmentDeadlineType.END_DATE, past))
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_PROJECT_DATE);
        }
    }

    @Nested
    @DisplayName("RECRUITMENT_COMPLETED(모집 완료 시) 방식은")
    class RecruitmentCompletedType {

        @Test
        @DisplayName("마감일이 없으면 정상 생성되고 마감일은 null을 반환한다")
        void creates_without_end_date() {
            // when
            RecruitmentDeadline deadline =
                    new RecruitmentDeadline(RecruitmentDeadlineType.RECRUITMENT_COMPLETED, null);

            // then
            assertThat(deadline.resolveEndDate()).isNull();
        }

        @Test
        @DisplayName("마감일을 함께 지정하면 정책 예외를 던진다")
        void throws_when_end_date_is_present() {
            // given
            LocalDate endDate = LocalDate.now().plusDays(7);

            // when & then
            assertThatThrownBy(() ->
                    new RecruitmentDeadline(RecruitmentDeadlineType.RECRUITMENT_COMPLETED, endDate))
                    .isInstanceOf(CustomException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_RECRUITMENT_DEADLINE_POLICY);
        }
    }
}
