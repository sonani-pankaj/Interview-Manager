package com.interviewmanager.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.persistence.EntityNotFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNoResource(NoResourceFoundException ex) {
        // Static resources (favicon.ico, etc.) not found — return a clean 404 without error logging
        ModelAndView mav = new ModelAndView("error/not-found");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("message", "The requested resource was not found.");
        return mav;
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ModelAndView handleNotFound(EntityNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        ModelAndView mav = new ModelAndView("error/not-found");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(IllegalStateException.class)
    public Object handleIllegalState(IllegalStateException ex,
                                     jakarta.servlet.http.HttpServletRequest request) {
        log.warn("Illegal state: {}", ex.getMessage());
        // Return JSON for AJAX requests, HTML otherwise
        String acceptHeader = request.getHeader("Accept");
        if (acceptHeader != null && acceptHeader.contains("application/json")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", ex.getMessage(), "code", "ILLEGAL_STATE"));
        }
        ModelAndView mav = new ModelAndView("error/general");
        mav.setStatus(HttpStatus.CONFLICT);
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneral(Exception ex,
                                jakarta.servlet.http.HttpServletRequest request) {
        log.error("Unexpected error: {}", ex.getClass().getSimpleName());
        String acceptHeader = request.getHeader("Accept");
        if (acceptHeader != null && acceptHeader.contains("application/json")) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred.", "code", "INTERNAL_ERROR"));
        }
        ModelAndView mav = new ModelAndView("error/general");
        mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        mav.addObject("message", "An unexpected error occurred. Please try again.");
        return mav;
    }
}
