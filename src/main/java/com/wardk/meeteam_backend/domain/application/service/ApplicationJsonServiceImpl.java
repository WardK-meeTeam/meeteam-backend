package com.wardk.meeteam_backend.domain.application.service;

import com.wardk.meeteam_backend.domain.application.entity.ApplicationAnswerDocument;
import com.wardk.meeteam_backend.domain.application.entity.ApplicationQuestion;
import com.wardk.meeteam_backend.domain.application.entity.ProjectApplication;
import com.wardk.meeteam_backend.domain.application.repository.ApplicationAnswerDocumentRepository;
import com.wardk.meeteam_backend.domain.application.repository.ApplicationJsonSearchRepository;
import com.wardk.meeteam_backend.domain.application.repository.ApplicationQuestionRepository;
import com.wardk.meeteam_backend.domain.application.repository.ProjectApplicationRepository;
import com.wardk.meeteam_backend.domain.project.entity.Project;
import com.wardk.meeteam_backend.domain.project.repository.ProjectRepository;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import com.wardk.meeteam_backend.web.application.dto.request.ApplicationSearchRequest;
import com.wardk.meeteam_backend.web.application.dto.response.ApplicationSearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 동적 지원서 답변 - JSON 저장 방식 서비스 구현 (EAV 비교용, 병렬 구현).
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationJsonServiceImpl implements ApplicationJsonService {

    private final ProjectRepository projectRepository;
    private final ProjectApplicationRepository applicationRepository;
    private final ApplicationQuestionRepository applicationQuestionRepository;
    private final ApplicationAnswerDocumentRepository documentRepository;
    private final ApplicationJsonSearchRepository jsonSearchRepository;

    @Override
    public void saveAnswers(Long projectId, Long applicationId, Map<Long, String> answers) {
        ApplicationAnswerDocument document = documentRepository.findByApplicationId(applicationId)
                .map(existing -> {
                    existing.updateAnswers(answers);
                    return existing;
                })
                .orElseGet(() -> ApplicationAnswerDocument.of(applicationId, answers));

        documentRepository.save(document);

        log.info("JSON 답변 저장 - applicationId: {}, answerCount: {}", applicationId,
                (answers == null) ? 0 : answers.size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationSearchResponse> search(Long projectId, String requesterEmail,
                                                  ApplicationSearchRequest request) {
        // 1단계: 프로젝트 조회 및 리더 권한 검증
        Project project = projectRepository.findActiveById(projectId)
                .orElseThrow(() -> new CustomException(ErrorCode.PROJECT_NOT_FOUND));

        if (!project.getCreator().getEmail().equals(requesterEmail)) {
            throw new CustomException(ErrorCode.PROJECT_MEMBER_FORBIDDEN);
        }

        List<ApplicationSearchRequest.FilterCondition> filters =
                (request.filters() == null) ? List.of() : request.filters();

        // 2단계: JSON 쿼리로 조건을 만족하는 지원서 ID 조회 (한 행 JSON 에 AND 조건)
        List<Long> matchedIds = jsonSearchRepository.searchApplicationIds(projectId, filters);
        if (matchedIds.isEmpty()) {
            return List.of();
        }

        // 3단계: 질문 라벨 맵 + 지원서 로드 후 응답 구성
        Map<Long, String> questionLabels = applicationQuestionRepository
                .findByProjectIdOrderByDisplayOrderAsc(projectId).stream()
                .collect(Collectors.toMap(ApplicationQuestion::getId, ApplicationQuestion::getLabel));

        return applicationRepository.findAllById(matchedIds).stream()
                .map(application -> toResponse(application, questionLabels))
                .toList();
    }

    private ApplicationSearchResponse toResponse(ProjectApplication application,
                                                 Map<Long, String> questionLabels) {
        Map<Long, String> answers = documentRepository.findByApplicationId(application.getId())
                .map(ApplicationAnswerDocument::getAnswers)
                .orElseGet(Map::of);

        List<ApplicationSearchResponse.AnswerInfo> answerInfos = answers.entrySet().stream()
                .map(entry -> new ApplicationSearchResponse.AnswerInfo(
                        entry.getKey(),
                        questionLabels.getOrDefault(entry.getKey(), ""),
                        entry.getValue()
                ))
                .toList();

        return new ApplicationSearchResponse(
                application.getId(),
                application.getApplicant().getId(),
                application.getApplicant().getRealName(),
                application.getStatus().getDisplayName(),
                answerInfos
        );
    }
}
