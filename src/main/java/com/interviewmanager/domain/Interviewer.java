package com.interviewmanager.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "interviewer")
public class Interviewer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String name;

    @Size(max = 200)
    @Column(length = 200)
    private String department;

    @Email
    @Size(max = 320)
    @Column(length = 320)
    private String email;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "interviewer_question_groups",
        joinColumns = @JoinColumn(name = "interviewer_id"),
        inverseJoinColumns = @JoinColumn(name = "question_group_id")
    )
    private List<QuestionGroup> assignedGroups = new ArrayList<>();

    // --- Constructors ---

    public Interviewer() {}

    public Interviewer(String name, String department, String email) {
        this.name = name;
        this.department = department;
        this.email = email;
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

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<QuestionGroup> getAssignedGroups() {
        return assignedGroups;
    }

    public void setAssignedGroups(List<QuestionGroup> assignedGroups) {
        this.assignedGroups = assignedGroups;
    }
}
