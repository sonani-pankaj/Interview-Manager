package com.interviewmanager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.interviewmanager.domain.QuestionGroup;
import com.interviewmanager.service.QuestionGroupService;

@Controller
@RequestMapping("/question-groups")
public class QuestionGroupController {

    private final QuestionGroupService service;

    public QuestionGroupController(QuestionGroupService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("groups", service.findAll());
        return "questiongroup/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("group", new QuestionGroup());
        return "questiongroup/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("group", service.findById(id));
        return "questiongroup/form";
    }

    @PostMapping
    public String save(@ModelAttribute QuestionGroup group, RedirectAttributes ra) {
        service.save(group);
        ra.addFlashAttribute("success", "Question Group saved successfully.");
        return "redirect:/question-groups";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("success", "Question Group deleted.");
        return "redirect:/question-groups";
    }
}
