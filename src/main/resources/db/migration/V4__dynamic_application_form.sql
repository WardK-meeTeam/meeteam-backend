-- 동적 지원서: 리더가 정의하는 질문(양식) + 지원자 답변(EAV, 타입별 컬럼)

-- 질문(양식 정의) - 프로젝트에 속함
CREATE TABLE application_question (
    application_question_id BIGINT        NOT NULL AUTO_INCREMENT,
    project_id              BIGINT        NOT NULL,
    label                   VARCHAR(200)  NOT NULL,
    input_type              VARCHAR(20)   NOT NULL,
    required                BIT(1)        NOT NULL,
    options_csv             VARCHAR(1000) NULL,
    display_order           INT           NOT NULL,
    created_at              DATETIME(6)   NULL,
    edited_at               DATETIME(6)   NULL,
    PRIMARY KEY (application_question_id),
    CONSTRAINT fk_application_question_project
        FOREIGN KEY (project_id) REFERENCES project (project_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 답변(EAV) - 값을 타입별 컬럼(val_text / val_int)으로 분리 저장
CREATE TABLE application_answer (
    application_answer_id BIGINT       NOT NULL AUTO_INCREMENT,
    application_id        BIGINT       NOT NULL,
    question_id           BIGINT       NOT NULL,
    val_text              VARCHAR(500) NULL,
    val_int               INT          NULL,
    created_at            DATETIME(6)  NULL,
    edited_at             DATETIME(6)  NULL,
    PRIMARY KEY (application_answer_id),
    CONSTRAINT uk_answer_pair UNIQUE (application_id, question_id),
    CONSTRAINT fk_application_answer_application
        FOREIGN KEY (application_id) REFERENCES project_member_application (project_application_id),
    CONSTRAINT fk_application_answer_question
        FOREIGN KEY (question_id) REFERENCES application_question (application_question_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 조회/필터 인덱스
CREATE INDEX idx_application_question_project ON application_question (project_id);
CREATE INDEX idx_application_answer_application ON application_answer (application_id);
-- 타입별 컬럼 덕분에 숫자/문자 필터가 인덱스를 탈 수 있음 (CAST 불필요)
CREATE INDEX idx_application_answer_q_int ON application_answer (question_id, val_int);
CREATE INDEX idx_application_answer_q_text ON application_answer (question_id, val_text);
