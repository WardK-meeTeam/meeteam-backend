package com.wardk.meeteam_backend.fixture;

import com.wardk.meeteam_backend.domain.member.entity.Gender;
import com.wardk.meeteam_backend.domain.member.entity.Member;

import java.time.LocalDate;

/**
 * Member 테스트 픽스처.
 *
 * <p>프로덕션의 실제 회원가입 팩토리({@link Member#createSejongMember})를 그대로 호출하고,
 * 테스트가 관심 없는 값(생년월일·성별·깃허브·블로그 등)은 더미로 채운다.
 * 덕분에 프로덕션 도메인에 테스트 전용 코드를 두지 않으면서, 실제 가입과 동일한 형태의
 * 회원 객체로 검증할 수 있다.
 */
public class MemberFixture {

    private static final LocalDate DUMMY_BIRTH = LocalDate.of(1998, 3, 15);
    private static final Gender DUMMY_GENDER = Gender.MALE;
    private static final String DUMMY_PASSWORD = "dummy-password";

    /**
     * 학번과 이름을 지정해 회원을 생성한다. 이메일은 {@code 학번@sju.ac.kr}로 만들어진다.
     */
    public static Member withStudentId(String studentId, String name) {
        return Member.createSejongMember(
                studentId, name, DUMMY_BIRTH, DUMMY_GENDER,
                null, null, DUMMY_PASSWORD, null);
    }

    /**
     * 이름만으로 회원을 생성한다. 학번은 이름에서 결정적으로 파생한다.
     */
    public static Member withName(String name) {
        return withStudentId(studentIdOf(name), name);
    }

    public static Member defaultMember() {
        return withStudentId("00000000", "테스트유저");
    }

    /**
     * 이름에 대응하는 결정적(deterministic) 8자리 학번을 생성한다.
     */
    public static String studentIdOf(String name) {
        return String.format("%08d", (name.hashCode() & 0x7fffffff) % 100_000_000);
    }
}
