package com.interviewmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.interviewmanager.domain.Interviewer;
import com.interviewmanager.repository.InterviewerRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class InterviewerService {

    private final InterviewerRepository repository;

    public InterviewerService(InterviewerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Interviewer> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Interviewer findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Interviewer not found: " + id));
    }

    @Transactional(readOnly = true)
    public Interviewer findByIdWithGroups(Long id) {
        Interviewer interviewer = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Interviewer not found: " + id));
        interviewer.getAssignedGroups().size(); // initialise lazy collection within transaction
        return interviewer;
    }

    @Transactional(readOnly = true)
    public List<Interviewer> findAllWithGroups() {
        List<Interviewer> interviewers = repository.findAll();
        interviewers.forEach(i -> i.getAssignedGroups().size()); // initialise lazy collections
        return interviewers;
    }

    @Transactional
    public Interviewer save(Interviewer interviewer) {
        return repository.save(interviewer);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Interviewer not found: " + id);
        }
        repository.deleteById(id);
    }
}
