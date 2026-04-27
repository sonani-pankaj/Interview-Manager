package com.interviewmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.interviewmanager.domain.QuestionGroup;
import com.interviewmanager.repository.QuestionGroupRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class QuestionGroupService {

    private final QuestionGroupRepository repository;

    public QuestionGroupService(QuestionGroupRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<QuestionGroup> findAll() {
        List<QuestionGroup> groups = repository.findAll();
        groups.forEach(g -> g.getQuestions().size()); // initialise lazy collection within transaction
        return groups;
    }

    @Transactional(readOnly = true)
    public QuestionGroup findById(Long id) {
        QuestionGroup group = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("QuestionGroup not found: " + id));
        group.getQuestions().size(); // initialise lazy collection within transaction
        return group;
    }

    @Transactional
    public QuestionGroup save(QuestionGroup group) {
        return repository.save(group);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("QuestionGroup not found: " + id);
        }
        repository.deleteById(id);
    }
}
