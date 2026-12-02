package com.wardk.meeteam_backend.acceptance.cucumber.steps;

import com.wardk.meeteam_backend.acceptance.cucumber.support.TestContext;
import io.cucumber.java.ko.그리고;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 여러 도메인에서 공통으로 사용하는 응답 검증 Step.
 */
public class CommonSteps {

    @Autowired
    private TestContext context;

    @그리고("{string} 메시지를 받는다")
    public void 메시지를_받는다(String expectedMessage) {
        String actual = context.getResponse().jsonPath().getString("message");
        assertThat(actual).isEqualTo(expectedMessage);
    }
}
