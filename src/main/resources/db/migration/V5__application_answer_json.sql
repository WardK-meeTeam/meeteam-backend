-- 동적 지원서 답변 - JSON 저장 방식 (EAV 비교용, 별도 테이블)
-- 한 지원서의 모든 답변을 하나의 JSON 컬럼에 통째로 저장합니다.

CREATE TABLE application_answer_doc (
    application_answer_doc_id BIGINT      NOT NULL AUTO_INCREMENT,
    application_id            BIGINT      NOT NULL,
    answers                   JSON        NULL,
    created_at                DATETIME(6) NULL,
    edited_at                 DATETIME(6) NULL,
    PRIMARY KEY (application_answer_doc_id),
    CONSTRAINT uk_answer_doc_application UNIQUE (application_id),
    CONSTRAINT fk_answer_doc_application
        FOREIGN KEY (application_id) REFERENCES project_member_application (project_application_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;