package com.wardk.meeteam_backend.acceptance.cucumber.steps;

import com.wardk.meeteam_backend.acceptance.cucumber.factory.MemberFactory;
import com.wardk.meeteam_backend.acceptance.cucumber.support.TestContext;
import com.wardk.meeteam_backend.domain.member.entity.Member;
import io.cucumber.java.ko.먼저;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 인증 관련 공통 Step.
 * 회원을 생성하고 JWT 토큰을 발급하여 시나리오 컨텍스트에 보관한다.
 */
public class AuthSteps {

    @Autowired
    private MemberFactory memberFactory;

    @Autowired
    private TestContext context;

    @먼저("{string} 회원이 로그인한 상태이다")
    public void 회원이_로그인한_상태이다(String name) {
        Member member = memberFactory.createMember(name);
        String token = memberFactory.issueAccessToken(member);
        context.members().putMemberId(name, member.getId());
        context.members().putToken(name, token);
    }

    @먼저("로그인하지 않은 상태이다")
    public void 로그인하지_않은_상태이다() {
        // 토큰을 발급하지 않는다. 이후 요청은 인증 헤더 없이 전송된다.
    }
}
