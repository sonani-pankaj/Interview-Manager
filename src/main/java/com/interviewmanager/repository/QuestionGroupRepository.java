package com.interviewmanager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.interviewmanager.domain.QuestionGroup;

public interface QuestionGroupRepository extends JpaRepository<QuestionGroup, Long> {

    Optional<QuestionGroup> findByName(String name);

    boolean existsByName(String name);
}
