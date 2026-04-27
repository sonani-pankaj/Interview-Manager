package com.interviewmanager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.interviewmanager.domain.Interviewer;

public interface InterviewerRepository extends JpaRepository<Interviewer, Long> {

    List<Interviewer> findByDepartment(String department);
}
