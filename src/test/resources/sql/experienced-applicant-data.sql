 -- 경험 필터 지원자 조회 테스트 시드 데이터
-- @Nested + @Sql 트랜잭션 경계 이슈 대비: 자식 → 부모 순으로 정리
DELETE FROM project_member_application;
DELETE FROM project;
DELETE FROM job_position;
DELETE FROM job_field;
DELETE FROM member;

-- 지원서 FK(job_position_id)를 만족시키기 위한 최소 직군/직무
INSERT INTO job_field (job_field_id, code, name) VALUES
    (1, 'BACKEND', '백엔드');

INSERT INTO job_position (job_position_id, job_field_id, code, name) VALUES
    (1, 1, 'JAVA_SPRING', 'Java/Spring');

-- 회원: project_count, deleted_at 조건 검증용
--   2(20, active)  / 4(18, active) → 포함 (project_count >= 18)
--   3(5, active)                    → 제외 (기준 미달)
--   5(30, withdrawn)                → 제외 (deleted_at IS NOT NULL)
INSERT INTO member (member_id, email, real_name, role, project_count, version, deleted_at) VALUES
    (1, 'leader@sju.ac.kr',    '팀장',           'USER', 0,  0, NULL),
    (2, 'senior@sju.ac.kr',    '경험많은지원자', 'USER', 20, 0, NULL),
    (3, 'junior@sju.ac.kr',    '경험적은지원자', 'USER', 5,  0, NULL),
    (4, 'boundary@sju.ac.kr',  '경계값지원자',   'USER', 18, 0, NULL),
    (5, 'withdrawn@sju.ac.kr', '탈퇴지원자',     'USER', 30, 0, '2026-01-01 00:00:00');

INSERT INTO project (project_id, creator_id, project_name, recruitment_deadline_type, like_count, is_deleted) VALUES
    (100, 1, '경험 필터 대상 프로젝트', 'END_DATE', 0, FALSE),
    (200, 1, '다른 프로젝트',          'END_DATE', 0, FALSE);

-- 지원서: status, project_id 조건 검증용
--   1000(proj100, m2, PENDING)   → 포함
--   1002(proj100, m4, PENDING)   → 포함 (경계값)
--   1001(proj100, m3, PENDING)   → 제외 (project_count 미달)
--   1003(proj100, m5, PENDING)   → 제외 (탈퇴 회원)
--   1004(proj100, m2, ACCEPTED)  → 제외 (PENDING 아님)
--   1005(proj200, m2, PENDING)   → 제외 (다른 프로젝트)
INSERT INTO project_member_application
    (project_application_id, project_id, member_id, job_position_id, status, motivation, created_at) VALUES
    (1000, 100, 2, 1, 'PENDING',  '지원합니다', '2026-05-01 10:00:00'),
    (1001, 100, 3, 1, 'PENDING',  '지원합니다', '2026-05-01 11:00:00'),
    (1002, 100, 4, 1, 'PENDING',  '지원합니다', '2026-05-01 12:00:00'),
    (1003, 100, 5, 1, 'PENDING',  '지원합니다', '2026-05-01 13:00:00'),
    (1004, 100, 2, 1, 'ACCEPTED', '지원합니다', '2026-05-01 14:00:00'),
    (1005, 200, 2, 1, 'PENDING',  '지원합니다', '2026-05-01 15:00:00');