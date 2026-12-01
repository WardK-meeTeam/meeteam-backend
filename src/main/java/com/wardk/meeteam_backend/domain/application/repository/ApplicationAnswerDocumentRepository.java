package com.wardk.meeteam_backend.domain.application.repository;

import com.wardk.meeteam_backend.domain.application.entity.ApplicationAnswerDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationAnswerDocumentRepository extends JpaRepository<ApplicationAnswerDocument, Long> {

    Optional<ApplicationAnswerDocument> findByApplicationId(Long applicationId);
}