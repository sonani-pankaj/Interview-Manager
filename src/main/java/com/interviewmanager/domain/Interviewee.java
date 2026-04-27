package com.interviewmanager.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "interviewee")
public class Interviewee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String name;

    @Email
    @Size(max = 320)
    @Column(length = 320)
    private String email;

    @Size(max = 200)
    @Column(name = "target_role", length = 200)
    private String targetRole;

    @Column(name = "resume_notes", columnDefinition = "TEXT")
    private String resumeNotes;

    // --- Constructors ---

    public Interviewee() {}

    public Interviewee(String name, String email, String targetRole) {
        this.name = name;
        this.email = email;
        this.targetRole = targetRole;
    }

    // --- Getters & Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public String getResumeNotes() {
        return resumeNotes;
    }

    public void setResumeNotes(String resumeNotes) {
        this.resumeNotes = resumeNotes;
    }
}
