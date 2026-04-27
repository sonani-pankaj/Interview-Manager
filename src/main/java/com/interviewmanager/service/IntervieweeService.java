package com.interviewmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.interviewmanager.domain.Interviewee;
import com.interviewmanager.repository.IntervieweeRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class IntervieweeService {

    private final IntervieweeRepository repository;

    public IntervieweeService(IntervieweeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Interviewee> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Interviewee findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Interviewee not found: " + id));
    }

    @Transactional
    public Interviewee save(Interviewee interviewee) {
        return repository.save(interviewee);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Interviewee not found: " + id);
        }
        repository.deleteById(id);
    }
}
