package com.interviewmanager.controller;

import java.util.Arrays;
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

import com.interviewmanager.domain.Question;
import com.interviewmanager.domain.QuestionGroup;
import com.interviewmanager.service.QuestionGroupService;
import com.interviewmanager.service.QuestionService;

@Controller
@RequestMapping("/question-groups/{groupId}/questions")
public class QuestionController {

    private final QuestionService questionService;
    private final QuestionGroupService groupService;

    public QuestionController(QuestionService questionService, QuestionGroupService groupService) {
        this.questionService = questionService;
        this.groupService = groupService;
    }

    @GetMapping
    public String list(@PathVariable Long groupId, Model model) {
        QuestionGroup group = groupService.findById(groupId);
        model.addAttribute("group", group);
        model.addAttribute("questions", questionService.findByGroupId(groupId));
        return "question/list";
    }

    @GetMapping("/new")
    public String newForm(@PathVariable Long groupId, Model model) {
        model.addAttribute("group", groupService.findById(groupId));
        model.addAttribute("question", new Question());
        model.addAttribute("hintsText", "");
        return "question/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long groupId, @PathVariable Long id, Model model) {
        QuestionGroup group = groupService.findById(groupId);
        Question question = questionService.findById(id);
        String hintsText = question.getHints() != null
                ? String.join("\n", question.getHints())
                : "";
        model.addAttribute("group", group);
        model.addAttribute("question", question);
        model.addAttribute("hintsText", hintsText);
        return "question/form";
    }

    @PostMapping
    public String save(@PathVariable Long groupId,
                       @ModelAttribute Question question,
                       @RequestParam(value = "hintsText", required = false, defaultValue = "") String hintsText,
                       RedirectAttributes ra) {
        QuestionGroup group = groupService.findById(groupId);
        question.setQuestionGroup(group);
        List<String> hints = Arrays.stream(hintsText.split("\\n"))
                .map(String::trim)
                .filter(h -> !h.isEmpty())
                .collect(Collectors.toList());
        question.setHints(hints);
        questionService.save(question);
        ra.addFlashAttribute("success", "Question saved successfully.");
        return "redirect:/question-groups/" + groupId + "/questions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long groupId, @PathVariable Long id, RedirectAttributes ra) {
        questionService.delete(id);
        ra.addFlashAttribute("success", "Question deleted.");
        return "redirect:/question-groups/" + groupId + "/questions";
    }
}
