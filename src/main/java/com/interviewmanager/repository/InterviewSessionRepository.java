package com.interviewmanager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.interviewmanager.domain.InterviewSession;
import com.interviewmanager.domain.Interviewer;
import com.interviewmanager.domain.SessionStatus;

public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

       @Query("SELECT s FROM InterviewSession s " +
                 "LEFT JOIN FETCH s.interviewer " +
                 "LEFT JOIN FETCH s.interviewee " +
                 "LEFT JOIN FETCH s.questionGroup " +
                 "ORDER BY s.scheduledAt DESC")
       List<InterviewSession> findAllWithDetailsOrderedByDateDesc();

    @Query("SELECT s FROM InterviewSession s " +
           "JOIN FETCH s.interviewer " +
           "JOIN FETCH s.interviewee " +
           "JOIN FETCH s.questionGroup " +
           "WHERE s.id = :id")
    Optional<InterviewSession> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT s FROM InterviewSession s " +
           "JOIN FETCH s.interviewer " +
           "JOIN FETCH s.interviewee " +
           "JOIN FETCH s.questionGroup qg " +
           "LEFT JOIN FETCH qg.questions " +
           "WHERE s.id = :id")
    Optional<InterviewSession> findByIdWithQuestions(@Param("id") Long id);

    List<InterviewSession> findByStatus(SessionStatus status);

    List<InterviewSession> findByInterviewer(Interviewer interviewer);

    List<InterviewSession> findAllByOrderByScheduledAtDesc();

    @Query("SELECT COUNT(s) FROM InterviewSession s WHERE s.status = :status")
    long countByStatus(SessionStatus status);
}
