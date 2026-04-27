package com.interviewmanager.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.interviewmanager.domain.Interviewer;
import com.interviewmanager.domain.QuestionGroup;
import com.interviewmanager.service.InterviewerService;
import com.interviewmanager.service.QuestionGroupService;

@Controller
@RequestMapping("/interviewers")
public class InterviewerController {

    private final InterviewerService service;
    private final QuestionGroupService groupService;

    public InterviewerController(InterviewerService service, QuestionGroupService groupService) {
        this.service = service;
        this.groupService = groupService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("interviewers", service.findAllWithGroups());
        return "interviewer/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("interviewer", new Interviewer());
        model.addAttribute("allGroups", groupService.findAll());
        model.addAttribute("assignedGroupIds", new ArrayList<Long>());
        return "interviewer/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Interviewer interviewer = service.findByIdWithGroups(id);
        List<Long> assignedIds = interviewer.getAssignedGroups().stream()
                .map(QuestionGroup::getId)
                .collect(Collectors.toList());
        model.addAttribute("interviewer", interviewer);
        model.addAttribute("allGroups", groupService.findAll());
        model.addAttribute("assignedGroupIds", assignedIds);
        return "interviewer/form";
    }

    @PostMapping
    public String save(@ModelAttribute Interviewer interviewer,
                       @RequestParam(value = "assignedGroupIds", required = false) List<Long> groupIds,
                       RedirectAttributes ra) {
        List<QuestionGroup> groups = groupIds != null
                ? groupIds.stream().map(groupService::findById).collect(Collectors.toList())
                : new ArrayList<>();
        interviewer.setAssignedGroups(groups);
        service.save(interviewer);
        ra.addFlashAttribute("success", "Interviewer saved successfully.");
        return "redirect:/interviewers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("success", "Interviewer deleted.");
        return "redirect:/interviewers";
    }
}
