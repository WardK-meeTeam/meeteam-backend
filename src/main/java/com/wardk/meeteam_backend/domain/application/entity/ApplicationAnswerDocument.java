package com.wardk.meeteam_backend.domain.application.entity;

import com.wardk.meeteam_backend.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;

/**
 * 동적 지원서 답변 - JSON 저장 방식 (EAV 비교용, 병렬 구현).
 *
 * <p>EAV({@link ApplicationAnswer}) 가 답변을 질문 수만큼 "여러 행"으로 쪼개는 것과 달리,
 * 이 방식은 한 지원서의 모든 답변을 <b>하나의 JSON 컬럼</b>에 통째로 담습니다.
 * (questionId -&gt; 값)
 *
 * <p>기존 EAV 테이블/흐름은 그대로 두고 별도 테이블({@code application_answer_doc})에 저장합니다.
 */
@Entity
@Getter
@Table(
        name = "application_answer_doc",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_answer_doc_application", columnNames = "application_id"
        )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ApplicationAnswerDocument extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_answer_doc_id")
    private Long id;

    /** 지원서(ProjectApplication) 식별자. 느슨한 참조로 기존 엔티티를 건드리지 않습니다. */
    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    /** 답변 전체를 담는 JSON 컬럼. {@code {"1":"github.com/heeun","2":"20"}} */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "answers")
    private Map<Long, String> answers = new HashMap<>();

    private ApplicationAnswerDocument(Long applicationId, Map<Long, String> answers) {
        this.applicationId = applicationId;
        this.answers = (answers == null) ? new HashMap<>() : answers;
    }

    public static ApplicationAnswerDocument of(Long applicationId, Map<Long, String> answers) {
        return new ApplicationAnswerDocument(applicationId, answers);
    }

    public void updateAnswers(Map<Long, String> answers) {
        this.answers = (answers == null) ? new HashMap<>() : answers;
    }
}