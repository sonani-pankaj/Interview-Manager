package com.interviewmanager.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.interviewmanager.domain.InterviewSession;
import com.interviewmanager.domain.Question;
import com.interviewmanager.service.InterviewSessionService;
import com.interviewmanager.service.IntervieweeService;
import com.interviewmanager.service.InterviewerService;
import com.interviewmanager.service.QuestionGroupService;

@Controller
@RequestMapping("/sessions")
public class InterviewSessionController {

    private final InterviewSessionService sessionService;
    private final InterviewerService interviewerService;
    private final IntervieweeService intervieweeService;
    private final QuestionGroupService questionGroupService;

    public InterviewSessionController(InterviewSessionService sessionService,
                                      InterviewerService interviewerService,
                                      IntervieweeService intervieweeService,
                                      QuestionGroupService questionGroupService) {
        this.sessionService = sessionService;
        this.interviewerService = interviewerService;
        this.intervieweeService = intervieweeService;
        this.questionGroupService = questionGroupService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("sessions", sessionService.findAllOrderedByDate());
        return "session/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("interviewSession", new InterviewSession());
        model.addAttribute("interviewers", interviewerService.findAll());
        model.addAttribute("interviewees", intervieweeService.findAll());
        model.addAttribute("questionGroups", questionGroupService.findAll());
        return "session/form";
    }

    @PostMapping
    public String create(@ModelAttribute InterviewSession session,
                         @RequestParam Long interviewerId,
                         @RequestParam Long intervieweeId,
                         @RequestParam Long questionGroupId,
                         RedirectAttributes ra) {
        session.setInterviewer(interviewerService.findById(interviewerId));
        session.setInterviewee(intervieweeService.findById(intervieweeId));
        session.setQuestionGroup(questionGroupService.findById(questionGroupId));
        InterviewSession saved = sessionService.scheduleSession(session);
        ra.addFlashAttribute("success", "Session scheduled successfully.");
        return "redirect:/sessions/" + saved.getId();
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        InterviewSession session = sessionService.findByIdWithDetails(id);
        model.addAttribute("interviewSession", session);
        model.addAttribute("canJoin", sessionService.canJoin(session));
        return "session/view";
    }

    @PostMapping("/{id}/join")
    public String join(@PathVariable Long id, RedirectAttributes ra) {
        try {
            sessionService.joinSession(id);
            return "redirect:/sessions/" + id + "/active";
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/sessions/" + id;
        }
    }

    @GetMapping("/{id}/active")
    public String active(@PathVariable Long id, Model model) {
        InterviewSession session = sessionService.findByIdWithDetails(id);
        List<Question> questions = sessionService.getQuestionsForSession(id);
        model.addAttribute("interviewSession", session);
        model.addAttribute("questions", questions);
        model.addAttribute("questionCount", questions.size());
        return "session/active";
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id, RedirectAttributes ra) {
        sessionService.completeSession(id);
        ra.addFlashAttribute("success", "Session marked as completed.");
        return "redirect:/sessions/" + id + "/feedback";
    }

    /**
     * AJAX endpoint — saves submitted code. Returns JSON.
     */
    @PostMapping(value = "/{id}/code", produces = "application/json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveCode(@PathVariable Long id,
                                                        @RequestBody Map<String, String> body) {
        String code = body.get("code");
        sessionService.submitCode(id, code);
        return ResponseEntity.ok(Map.of("saved", true, "sessionId", id));
    }

    /**
     * AJAX endpoint — returns question fields by index for JS navigation.
     */
    @GetMapping(value = "/{id}/questions/{index}", produces = "application/json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getQuestion(@PathVariable Long id,
                                                            @PathVariable int index) {
        InterviewSession session = sessionService.findById(id);
        List<Question> questions = session.getQuestionGroup() != null
                ? session.getQuestionGroup().getQuestions()
                : List.of();

        if (index < 0 || index >= questions.size()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Question index out of range", "code", "OUT_OF_RANGE"));
        }

        Question q = questions.get(index);
        return ResponseEntity.ok(Map.of(
                "index", index,
                "total", questions.size(),
                "title", q.getTitle() != null ? q.getTitle() : "",
                "problemDescription", q.getProblemDescription() != null ? q.getProblemDescription() : "",
                "hints", q.getHints() != null ? q.getHints() : List.of(),
                "hasSolution", q.getSolution() != null && !q.getSolution().isBlank()
        ));
    }
}
