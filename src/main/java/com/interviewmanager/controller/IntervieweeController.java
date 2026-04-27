package com.interviewmanager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.interviewmanager.domain.Interviewee;
import com.interviewmanager.service.IntervieweeService;

@Controller
@RequestMapping("/interviewees")
public class IntervieweeController {

    private final IntervieweeService service;

    public IntervieweeController(IntervieweeService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("interviewees", service.findAll());
        return "interviewee/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("interviewee", new Interviewee());
        return "interviewee/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("interviewee", service.findById(id));
        return "interviewee/form";
    }

    @PostMapping
    public String save(@ModelAttribute Interviewee interviewee, RedirectAttributes ra) {
        service.save(interviewee);
        ra.addFlashAttribute("success", "Interviewee saved successfully.");
        return "redirect:/interviewees";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("success", "Interviewee deleted.");
        return "redirect:/interviewees";
    }
}
