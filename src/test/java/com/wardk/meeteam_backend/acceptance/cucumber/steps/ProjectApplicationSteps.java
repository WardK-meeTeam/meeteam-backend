package com.wardk.meeteam_backend.acceptance.cucumber.steps;

import com.wardk.meeteam_backend.acceptance.cucumber.api.ProjectApplicationApi;
import com.wardk.meeteam_backend.acceptance.cucumber.api.ProjectCreateApi;
import com.wardk.meeteam_backend.acceptance.cucumber.support.TestContext;
import com.wardk.meeteam_backend.acceptance.cucumber.support.TestRepositorySupport;
import com.wardk.meeteam_backend.domain.application.entity.ApplicationStatus;
import com.wardk.meeteam_backend.domain.application.entity.ProjectApplication;
import com.wardk.meeteam_backend.domain.job.entity.JobPositionCode;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.ko.그러면;
import io.cucumber.java.ko.만약;
import io.cucumber.java.ko.먼저;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * 프로젝트 지원 인수 테스트 Step.
 */
public class ProjectApplicationSteps {

    private static final String DEFAULT_CATEGORY = "CAPSTONE";
    private static final String DEFAULT_PROJECT_NAME = "테스트 프로젝트";

    @Autowired
    private ProjectCreateApi projectCreateApi;

    @Autowired
    private ProjectApplicationApi projectApplicationApi;

    @Autowired
    private TestContext context;

    @Autowired
    private TestRepositorySupport repositories;

    // ==================== 프로젝트 등록 (Given) ====================

    @먼저("{string} 회원이 다음 포지션을 모집하는 프로젝트를 등록했다")
    public void 회원이_다음_포지션을_모집하는_프로젝트를_등록했다(String leaderName, DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps();
        List<Map<String, Object>> recruitments = rows.stream()
                .map(row -> projectCreateApi.모집포지션_생성(
                        row.get("직군"), row.get("포지션"), Integer.parseInt(row.get("모집인원").trim())))
                .toList();
        registerProject(leaderName, recruitments);
    }

    @먼저("{string} 회원이 {string} 포지션 {int}명을 모집하는 프로젝트를 등록했다")
    public void 회원이_포지션_n명을_모집하는_프로젝트를_등록했다(String leaderName, String position, int count) {
        String[] parts = position.split(" - ");
        Map<String, Object> recruitment = projectCreateApi.모집포지션_생성(parts[0].trim(), parts[1].trim(), count);
        registerProject(leaderName, List.of(recruitment));
    }

    private void registerProject(String leaderName, List<Map<String, Object>> recruitments) {
        ExtractableResponse<Response> response = projectCreateApi.생성_여러_포지션(
                token(leaderName), DEFAULT_PROJECT_NAME, DEFAULT_CATEGORY, recruitments);
        assertThat(response.statusCode()).isEqualTo(200);

        Long projectId = response.jsonPath().getLong("result.id");
        context.project().setId(projectId);
        context.project().setLeaderName(leaderName);
    }

    // ==================== 지원 (When / Given) ====================

    @만약("{string} 회원이 {string} 포지션에 지원하면")
    public void 회원이_포지션에_지원하면(String applicantName, String position) {
        apply(applicantName, position);
    }

    @먼저("{string} 회원이 {string} 포지션에 지원한 상태이다")
    public void 회원이_포지션에_지원한_상태이다(String applicantName, String position) {
        apply(applicantName, position);
        assertThat(context.getResponse().statusCode()).isEqualTo(200);
    }

    private void apply(String applicantName, String position) {
        JobPositionCode positionCode = projectCreateApi.포지션_문자열_파싱(position);
        ExtractableResponse<Response> response = projectApplicationApi.지원(
                token(applicantName), context.project().getId(), positionCode.name(),
                applicantName + " 님의 지원 동기입니다.");
        context.setResponse(response);

        if (response.statusCode() == 200) {
            Long applicationId = response.jsonPath().getLong("result.applicationId");
            context.members().putApplicationId(applicantName, applicationId);
        }
    }

    // ==================== 승인 / 거절 (When / Given) ====================

    @만약("리더 {string} 회원이 {string} 회원의 지원을 승인하면")
    public void 리더가_지원을_승인하면(String leaderName, String applicantName) {
        decide(leaderName, applicantName, ApplicationStatus.ACCEPTED.name());
    }

    @만약("리더 {string} 회원이 {string} 회원의 지원을 거절하면")
    public void 리더가_지원을_거절하면(String leaderName, String applicantName) {
        decide(leaderName, applicantName, ApplicationStatus.REJECTED.name());
    }

    @먼저("리더 {string} 회원이 {string} 회원의 지원을 승인한 상태이다")
    public void 리더가_지원을_승인한_상태이다(String leaderName, String applicantName) {
        decide(leaderName, applicantName, ApplicationStatus.ACCEPTED.name());
        assertThat(context.getResponse().statusCode()).isEqualTo(200);
    }

    private void decide(String leaderName, String applicantName, String decision) {
        Long applicationId = context.members().getApplicationId(applicantName);
        ExtractableResponse<Response> response = projectApplicationApi.결정(
                token(leaderName), context.project().getId(), applicationId, decision);
        context.setResponse(response);
    }

    // ==================== 검증 (Then) ====================

    @그러면("지원이 접수된다")
    public void 지원이_접수된다() {
        ExtractableResponse<Response> response = context.getResponse();
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("code")).isEqualTo("COMMON200");
    }

    @그러면("지원이 거부된다")
    public void 지원이_거부된다() {
        assertThat(context.getResponse().statusCode()).isGreaterThanOrEqualTo(400);
    }

    @그러면("{string} 회원의 지원 상태는 {string}이다")
    public void 회원의_지원_상태는(String applicantName, String koreanStatus) {
        Long applicationId = context.members().getApplicationId(applicantName);
        ProjectApplication application = repositories.projectApplication().findById(applicationId)
                .orElseThrow(() -> new AssertionError("지원서를 찾을 수 없습니다: " + applicantName));
        assertThat(application.getStatus()).isEqualTo(toStatus(koreanStatus));
    }

    @그러면("{string} 회원이 프로젝트 팀원으로 등록된다")
    public void 회원이_프로젝트_팀원으로_등록된다(String memberName) {
        Long projectId = context.project().getId();
        Long memberId = context.members().getMemberId(memberName);
        assertThat(repositories.projectMember().existsByProjectIdAndMemberId(projectId, memberId)).isTrue();
    }

    @그러면("{string} 회원에게 알림이 발송된다")
    public void 회원에게_알림이_발송된다(String memberName) {
        Long memberId = context.members().getMemberId(memberName);
        awaitUntil(() -> repositories.notification().findUnreadCount(memberId) >= 1);
    }

    // ==================== Helper ====================

    private String token(String memberName) {
        return context.members().getToken(memberName);
    }

    private ApplicationStatus toStatus(String koreanStatus) {
        return switch (koreanStatus) {
            case "대기중" -> ApplicationStatus.PENDING;
            case "승인됨" -> ApplicationStatus.ACCEPTED;
            case "거절됨" -> ApplicationStatus.REJECTED;
            case "취소됨" -> ApplicationStatus.CANCELLED;
            default -> throw new IllegalArgumentException("알 수 없는 지원 상태: " + koreanStatus);
        };
    }

    /**
     * 알림 저장 등 커밋 직후 비동기 반영을 고려해 최대 3초간 폴링한다.
     */
    private void awaitUntil(BooleanSupplier condition) {
        for (int i = 0; i < 30; i++) {
            if (condition.getAsBoolean()) {
                return;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("대기 중 인터럽트 발생");
            }
        }
        fail("기대한 조건이 제한 시간 내에 충족되지 않았습니다.");
    }
}
