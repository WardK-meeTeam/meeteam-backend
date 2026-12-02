package com.wardk.meeteam_backend.domain.application.repository;

import com.wardk.meeteam_backend.web.application.dto.request.ApplicationSearchRequest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JSON 저장 방식의 답변 필터 검색 구현 (MySQL 전용 - JSON 함수 사용).
 *
 * <p><b>EAV 와의 핵심 차이</b>: 한 지원서의 답변이 모두 <b>한 행의 JSON</b>에 있으므로,
 * 필터 조건마다 {@code EXISTS}/self-join 을 만들 필요 없이 <b>같은 행에 AND 조건</b>만 붙입니다.
 *
 * <p>다만 JSON 에서 꺼낸 값도 결국 문자열이라 NUMBER 비교는 다시 {@code CAST} 가 필요합니다.
 * (타입 문제는 generated column + 인덱스로 보완 가능 - 이 비교 구현에서는 생략)
 */
@Repository
public class ApplicationJsonSearchRepositoryImpl implements ApplicationJsonSearchRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Long> searchApplicationIds(Long projectId,
                                           List<ApplicationSearchRequest.FilterCondition> filters) {
        StringBuilder sql = new StringBuilder("""
                SELECT a.project_application_id
                FROM project_member_application a
                JOIN application_answer_doc d ON d.application_id = a.project_application_id
                WHERE a.project_id = :projectId
                  AND a.status = 'PENDING'
                """);

        // 필터 조건마다 "같은 행 JSON" 에 AND 조건 하나. (self-join / EXISTS 불필요)
        for (int i = 0; i < filters.size(); i++) {
            ApplicationSearchRequest.FilterCondition filter = filters.get(i);
            String extracted = "JSON_UNQUOTE(JSON_EXTRACT(d.answers, :path" + i + "))";

            switch (filter.operator()) {
                // NUMBER: JSON 에서 꺼낸 값도 문자열이라 CAST 필요 (EAV VARCHAR 와 동일한 한계)
                case GTE -> sql.append(" AND CAST(").append(extracted).append(" AS SIGNED) >= :val").append(i);
                case LTE -> sql.append(" AND CAST(").append(extracted).append(" AS SIGNED) <= :val").append(i);
                case EQ -> sql.append(" AND ").append(extracted).append(" = :val").append(i);
                case CONTAINS -> sql.append(" AND ").append(extracted).append(" LIKE :val").append(i);
            }
        }

        Query query = em.createNativeQuery(sql.toString());
        query.setParameter("projectId", projectId);

        for (int i = 0; i < filters.size(); i++) {
            ApplicationSearchRequest.FilterCondition filter = filters.get(i);
            query.setParameter("path" + i, "$.\"" + filter.questionId() + "\"");

            switch (filter.operator()) {
                case GTE, LTE -> query.setParameter("val" + i, Integer.parseInt(filter.value()));
                case CONTAINS -> query.setParameter("val" + i, "%" + filter.value() + "%");
                case EQ -> query.setParameter("val" + i, filter.value());
            }
        }

        List<?> rows = query.getResultList();
        return rows.stream()
                .map(value -> ((Number) value).longValue())
                .toList();
    }
}