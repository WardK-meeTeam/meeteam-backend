package com.wardk.meeteam_backend.acceptance.cucumber.factory;

import com.wardk.meeteam_backend.domain.member.entity.Member;
import com.wardk.meeteam_backend.domain.member.repository.MemberRepository;
import com.wardk.meeteam_backend.fixture.MemberFixture;
import com.wardk.meeteam_backend.global.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 인수 테스트용 회원 생성 및 인증 토큰 발급 헬퍼.
 *
 * <p>세종대 포털 인증은 외부 시스템에 의존하므로 테스트에서 직접 호출할 수 없다.
 * 대신 회원을 DB에 직접 저장한 뒤 {@link JwtUtil#createAccessToken(Member)}로
 * 액세스 토큰을 발급한다. {@code JwtFilter}는 토큰의 email로 회원을 조회하므로
 * 실제 로그인 흐름과 동일하게 인증이 동작한다.
 */
@Component
@RequiredArgsConstructor
public class MemberFactory {

    private final MemberRepository memberRepository;
    private final JwtUtil jwtUtil;

    /**
     * 이름으로 회원을 생성(이미 있으면 재사용)하고 저장된 엔티티를 반환한다.
     * 이름에서 결정적 학번을 파생하여 실제 가입과 동일한 형태({@code 학번@sju.ac.kr})로 만든다.
     */
    public Member createMember(String name) {
        String studentId = MemberFixture.studentIdOf(name);
        String email = studentId + "@sju.ac.kr";
        return memberRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseGet(() -> memberRepository.save(MemberFixture.withStudentId(studentId, name)));
    }

    /**
     * 회원의 액세스 토큰을 발급한다.
     */
    public String issueAccessToken(Member member) {
        return jwtUtil.createAccessToken(member);
    }
}
