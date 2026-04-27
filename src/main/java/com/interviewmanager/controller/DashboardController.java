package com.interviewmanager.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.interviewmanager.domain.InterviewSession;
import com.interviewmanager.domain.SessionStatus;
import com.interviewmanager.service.InterviewSessionService;

@Controller
@RequestMapping("/")
public class DashboardController {

    private final InterviewSessionService sessionService;

    public DashboardController(InterviewSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<InterviewSession> sessions = sessionService.findAllOrderedByDate();
        model.addAttribute("sessions", sessions);
        model.addAttribute("totalCount", sessions.size());
        model.addAttribute("scheduledCount", sessionService.countByStatus(SessionStatus.SCHEDULED));
        model.addAttribute("inProgressCount", sessionService.countByStatus(SessionStatus.IN_PROGRESS));
        model.addAttribute("completedCount", sessionService.countByStatus(SessionStatus.COMPLETED));
        return "dashboard/index";
    }
}
