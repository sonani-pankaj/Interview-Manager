package com.interviewmanager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.interviewmanager.domain.Question;
import com.interviewmanager.domain.QuestionGroup;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuestionGroup(QuestionGroup questionGroup);

    List<Question> findByQuestionGroupId(Long questionGroupId);
}
