package com.wardk.meeteam_backend.web.experiencedapplicant.controller;

import com.wardk.meeteam_backend.domain.application.entity.ApplicationStatus;
import com.wardk.meeteam_backend.domain.experiencedapplicant.service.ExperiencedApplicantService;
import com.wardk.meeteam_backend.web.experiencedapplicant.dto.response.ExperiencedApplicantResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExperiencedApplicantController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ExperiencedApplicantController 테스트")
class ExperiencedApplicantControllerTest {

    private static final String URL = "/api/projects/{projectId}/applications/experienced";
    private static final long PROJECT_ID = 100L;
    private static final int VALID_MIN_PROJECT_COUNT = 18;
    private static final int OUT_OF_RANGE_MIN_PROJECT_COUNT = 101;
    private static final long INCLUDED_MEMBER_ID = 2L;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExperiencedApplicantService experiencedApplicantService;

    @Nested
    @DisplayName("GET 경험 필터 지원자 목록 조회는")
    class GetExperiencedApplicants {

        @Test
        @DisplayName("minProjectCount가 허용 범위(0~100)를 벗어나면 400을 반환한다")
        void returns_400_when_min_project_count_is_out_of_range() throws Exception {
            mockMvc.perform(get(URL, PROJECT_ID)
                            .param("minProjectCount", String.valueOf(OUT_OF_RANGE_MIN_PROJECT_COUNT)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("유효한 요청이면 200과 지원자 목록을 반환한다")
        void returns_200_with_applicants_when_request_is_valid() throws Exception {
            given(experiencedApplicantService.findExperiencedApplicants(eq(PROJECT_ID), anyInt()))
                    .willReturn(List.of(sampleApplicant()));

            mockMvc.perform(get(URL, PROJECT_ID)
                            .param("minProjectCount", String.valueOf(VALID_MIN_PROJECT_COUNT)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.result[0].memberId").value(INCLUDED_MEMBER_ID));
        }
    }

    private ExperiencedApplicantResponse sampleApplicant() {
        return new ExperiencedApplicantResponse(
                1000L,
                LocalDateTime.of(2026, 5, 1, 10, 0),
                ApplicationStatus.PENDING,
                INCLUDED_MEMBER_ID,
                "경험많은지원자",
                20
        );
    }
}