package com.interviewmanager.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute
    public void addRequestUri(HttpServletRequest request, Model model) {
        String uri = (request != null) ? request.getRequestURI() : "";
        model.addAttribute("currentUri", uri != null ? uri : "");
    }
}
