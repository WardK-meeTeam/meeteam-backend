package com.wardk.meeteam_backend.domain.experiencedapplicant.service;

import com.wardk.meeteam_backend.domain.experiencedapplicant.repository.ExperiencedApplicantProjection;
import com.wardk.meeteam_backend.domain.experiencedapplicant.repository.ExperiencedApplicantRepository;
import com.wardk.meeteam_backend.domain.project.repository.ProjectRepository;
import com.wardk.meeteam_backend.global.exception.CustomException;
import com.wardk.meeteam_backend.global.response.ErrorCode;
import com.wardk.meeteam_backend.web.experiencedapplicant.dto.response.ExperiencedApplicantResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 경험 필터 지원자 조회 서비스 구현체.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExperiencedApplicantServiceImpl implements ExperiencedApplicantService {

    private final ExperiencedApplicantRepository experiencedApplicantRepository;
    private final ProjectRepository projectRepository;

    @Override
    public List<ExperiencedApplicantResponse> findExperiencedApplicants(Long projectId, int minProjectCount) {
        validateProjectExists(projectId);

        List<ExperiencedApplicantProjection> applicants =
                experiencedApplicantRepository.findExperiencedApplicants(projectId, minProjectCount);

        return toResponses(applicants);
    }

    private void validateProjectExists(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new CustomException(ErrorCode.PROJECT_NOT_FOUND);
        }
    }

    private List<ExperiencedApplicantResponse> toResponses(List<ExperiencedApplicantProjection> applicants) {
        return applicants.stream()
                .map(ExperiencedApplicantResponse::from)
                .toList();
    }
}