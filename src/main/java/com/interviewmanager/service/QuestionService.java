package com.interviewmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.interviewmanager.domain.Question;
import com.interviewmanager.repository.QuestionRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class QuestionService {

    private final QuestionRepository repository;

    public QuestionService(QuestionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Question> findAll() {
        List<Question> questions = repository.findAll();
        questions.forEach(q -> {
            q.getHints().size(); // initialise lazy @ElementCollection within transaction
            if (q.getQuestionGroup() != null) {
                q.getQuestionGroup().getName(); // initialise lazy association within transaction
            }
        });
        return questions;
    }

    @Transactional(readOnly = true)
    public List<Question> findByGroupId(Long groupId) {
        List<Question> questions = repository.findByQuestionGroupId(groupId);
        questions.forEach(q -> q.getHints().size()); // initialise lazy @ElementCollection within transaction
        return questions;
    }

    @Transactional(readOnly = true)
    public Question findById(Long id) {
        Question question = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Question not found: " + id));
        question.getHints().size(); // initialise lazy @ElementCollection within transaction
        if (question.getQuestionGroup() != null) {
            question.getQuestionGroup().getName(); // initialise lazy association within transaction
        }
        return question;
    }

    @Transactional
    public Question save(Question question) {
        return repository.save(question);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Question not found: " + id);
        }
        repository.deleteById(id);
    }
}
