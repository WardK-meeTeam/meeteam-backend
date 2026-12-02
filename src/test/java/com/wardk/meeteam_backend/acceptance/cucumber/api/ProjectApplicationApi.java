package com.wardk.meeteam_backend.acceptance.cucumber.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 프로젝트 지원 관련 API 호출 클래스.
 */
@Component
@RequiredArgsConstructor
public class ProjectApplicationApi {

    private final ObjectMapper objectMapper;

    /**
     * 프로젝트 지원 요청.
     */
    public ExtractableResponse<Response> 지원(String token, Long projectId,
                                            String jobPositionCode, String motivation) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("jobPositionCode", jobPositionCode);
        body.put("motivation", motivation);

        var spec = RestAssured.given().log().all()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .body(toJson(body));

        if (token != null) {
            spec.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        return spec
                .when()
                .post("/api/v1/projects/{projectId}/application", projectId)
                .then().log().all()
                .extract();
    }

    /**
     * 지원 승인/거절 요청 (리더).
     *
     * @param decision "ACCEPTED" 또는 "REJECTED"
     */
    public ExtractableResponse<Response> 결정(String token, Long projectId,
                                            Long applicationId, String decision) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("decision", decision);

        return RestAssured.given().log().all()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .body(toJson(body))
                .when()
                .post("/api/v1/projects/{projectId}/applications/{applicationId}/decision", projectId, applicationId)
                .then().log().all()
                .extract();
    }

    private String toJson(Map<String, Object> body) {
        try {
            return objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("지원 요청 본문 직렬화에 실패했습니다.", e);
        }
    }
}
