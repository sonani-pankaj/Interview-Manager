package com.interviewmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.interviewmanager.domain.Interviewee;

public interface IntervieweeRepository extends JpaRepository<Interviewee, Long> {
}
