package com.wardk.meeteam_backend.acceptance.cucumber.steps;

import com.wardk.meeteam_backend.acceptance.cucumber.api.ProjectCreateApi;
import com.wardk.meeteam_backend.acceptance.cucumber.support.TestContext;
import com.wardk.meeteam_backend.acceptance.cucumber.support.TestRepositorySupport;
import io.cucumber.java.ko.그러면;
import io.cucumber.java.ko.만약;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 프로젝트 등록 인수 테스트 Step.
 */
public class ProjectCreateSteps {

    private static final String DEFAULT_CATEGORY = "CAPSTONE";
    private static final String DEFAULT_JOB_FIELD = "BACKEND";
    private static final int DEFAULT_RECRUIT_COUNT = 2;

    @Autowired
    private ProjectCreateApi projectCreateApi;

    @Autowired
    private TestContext context;

    @Autowired
    private TestRepositorySupport repositories;

    // ==================== When ====================

    @만약("{string} 회원이 {string} 프로젝트를 등록하면")
    public void 회원이_프로젝트를_등록하면(String memberName, String projectName) {
        ExtractableResponse<Response> response = projectCreateApi.생성(
                token(memberName), projectName, DEFAULT_CATEGORY, DEFAULT_JOB_FIELD, DEFAULT_RECRUIT_COUNT);
        context.setResponse(response);
        context.project().setName(projectName);
        context.project().setLeaderName(memberName);
    }

    @만약("{string} 회원이 프로젝트명 없이 등록을 요청하면")
    public void 프로젝트명_없이_등록을_요청하면(String memberName) {
        context.setResponse(projectCreateApi.프로젝트명_누락_요청(token(memberName)));
    }

    @만약("{string} 회원이 모집 분야 없이 등록을 요청하면")
    public void 모집_분야_없이_등록을_요청하면(String memberName) {
        context.setResponse(projectCreateApi.모집포지션_누락_요청(token(memberName)));
    }

    @만약("{string} 회원이 마감 방식 없이 등록을 요청하면")
    public void 마감_방식_없이_등록을_요청하면(String memberName) {
        context.setResponse(projectCreateApi.마감방식_누락_요청(token(memberName)));
    }

    @만약("{string} 회원이 마감일 없이 마감일 방식으로 등록을 요청하면")
    public void 마감일_없이_마감일_방식으로_등록을_요청하면(String memberName) {
        context.setResponse(projectCreateApi.마감일_누락_요청(token(memberName)));
    }

    @만약("인증 없이 프로젝트 등록을 요청하면")
    public void 인증_없이_프로젝트_등록을_요청하면() {
        context.setResponse(projectCreateApi.비인증_생성_요청());
    }

    // ==================== Then ====================

    @그러면("프로젝트 등록에 성공한다")
    public void 프로젝트_등록에_성공한다() {
        ExtractableResponse<Response> response = context.getResponse();
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("code")).isEqualTo("COMMON200");

        Long projectId = response.jsonPath().getLong("result.id");
        assertThat(projectId).isNotNull();
        context.project().setId(projectId);
    }

    @그러면("프로젝트 등록에 실패한다")
    public void 프로젝트_등록에_실패한다() {
        assertThat(context.getResponse().statusCode()).isGreaterThanOrEqualTo(400);
    }

    @그러면("{string} 회원이 프로젝트 리더로 등록된다")
    public void 회원이_프로젝트_리더로_등록된다(String memberName) {
        Long projectId = context.project().getId();
        Long memberId = context.members().getMemberId(memberName);
        assertThat(repositories.projectMember().existsByProjectIdAndMemberId(projectId, memberId)).isTrue();
    }

    @그러면("인증에 실패한다")
    public void 인증에_실패한다() {
        ExtractableResponse<Response> response = context.getResponse();
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("code")).isEqualTo("UNAUTHORIZED");
    }

    // ==================== Helper ====================

    private String token(String memberName) {
        return context.members().getToken(memberName);
    }
}
