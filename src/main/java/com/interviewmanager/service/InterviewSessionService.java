package com.interviewmanager.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.interviewmanager.domain.InterviewSession;
import com.interviewmanager.domain.Question;
import com.interviewmanager.domain.SessionStatus;
import com.interviewmanager.repository.InterviewSessionRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class InterviewSessionService {

    private static final int JOIN_WINDOW_MINUTES = 15;

    private final InterviewSessionRepository repository;

    public InterviewSessionService(InterviewSessionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<InterviewSession> findAllOrderedByDate() {
        return repository.findAllWithDetailsOrderedByDateDesc();
    }

    @Transactional(readOnly = true)
    public InterviewSession findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("InterviewSession not found: " + id));
    }

    @Transactional(readOnly = true)
    public InterviewSession findByIdWithDetails(Long id) {
        return repository.findByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("InterviewSession not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Question> getQuestionsForSession(Long id) {
        InterviewSession session = repository.findByIdWithQuestions(id)
                .orElseThrow(() -> new EntityNotFoundException("InterviewSession not found: " + id));
        return session.getQuestionGroup() != null
                ? session.getQuestionGroup().getQuestions()
                : List.of();
    }

    @Transactional(readOnly = true)
    public List<InterviewSession> findByStatus(SessionStatus status) {
        return repository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public long countByStatus(SessionStatus status) {
        return repository.countByStatus(status);
    }

    @Transactional
    public InterviewSession scheduleSession(InterviewSession session) {
        session.setStatus(SessionStatus.SCHEDULED);
        return repository.save(session);
    }

    /**
     * Transitions a session to IN_PROGRESS if the current time is within
     * the ±{@value JOIN_WINDOW_MINUTES}-minute window or the session is already IN_PROGRESS.
     *
     * @throws IllegalStateException if the session cannot be joined yet
     */
    @Transactional
    public InterviewSession joinSession(Long id) {
        InterviewSession session = findById(id);
        if (!canJoin(session)) {
            throw new IllegalStateException(
                    "Session cannot be joined. It must be within " + JOIN_WINDOW_MINUTES +
                    " minutes of the scheduled time or already in progress.");
        }
        if (session.getStatus() == SessionStatus.SCHEDULED) {
            session.setStatus(SessionStatus.IN_PROGRESS);
            return repository.save(session);
        }
        return session;
    }

    /**
     * Saves the interviewee's submitted code to the session (last write wins).
     */
    @Transactional
    public InterviewSession submitCode(Long id, String code) {
        InterviewSession session = findById(id);
        session.setSubmittedCode(code);
        return repository.save(session);
    }

    @Transactional
    public InterviewSession completeSession(Long id) {
        InterviewSession session = findById(id);
        session.setStatus(SessionStatus.COMPLETED);
        return repository.save(session);
    }

    @Transactional
    public InterviewSession save(InterviewSession session) {
        return repository.save(session);
    }

    /**
     * Returns true if the session is joinable:
     * - Status is IN_PROGRESS, OR
     * - Status is SCHEDULED and current time is within ±{@value JOIN_WINDOW_MINUTES} minutes of scheduledAt
     */
    public boolean canJoin(InterviewSession session) {
        if (session.getStatus() == null) {
            return false;
        }
        if (session.getStatus() == SessionStatus.IN_PROGRESS) {
            return true;
        }
        if (session.getStatus() == SessionStatus.SCHEDULED) {
            if (session.getScheduledAt() == null) {
                return false;
            }
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime windowStart = session.getScheduledAt().minusMinutes(JOIN_WINDOW_MINUTES);
            LocalDateTime windowEnd = session.getScheduledAt().plusMinutes(JOIN_WINDOW_MINUTES);
            return !now.isBefore(windowStart) && !now.isAfter(windowEnd);
        }
        return false;
    }
}
