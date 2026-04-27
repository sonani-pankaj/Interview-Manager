package com.interviewmanager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.interviewmanager.domain.Feedback;
import com.interviewmanager.domain.InterviewSession;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    Optional<Feedback> findBySession(InterviewSession session);

    Optional<Feedback> findBySessionId(Long sessionId);
}
