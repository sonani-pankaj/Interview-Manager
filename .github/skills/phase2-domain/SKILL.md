---
name: phase2-domain
description: "Use when: adding or modifying a JPA entity, repository interface, or domain enum. Covers entity creation workflow, @ElementCollection hints, @Column TEXT fields, cascade strategy, and H2 schema verification."
---

# Phase 2 — Domain Layer Skill

## When to Use
- Creating a new JPA entity
- Adding fields to an existing entity
- Creating or modifying a `Repository` interface
- Adding or modifying an enum (`SessionStatus`, `Recommendation`)
- Troubleshooting schema generation or `@ElementCollection` issues

## Entity Creation Workflow

### Step 1 — Create the Entity
Place in `src/main/java/com/interviewmanager/domain/`

Required structure:
```java
package com.interviewmanager.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "my_entity")
public class MyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Long text fields:
    @Column(columnDefinition = "TEXT")
    private String description;

    // Hint/tag lists:
    @ElementCollection
    @CollectionTable(name = "my_entity_tags", joinColumns = @JoinColumn(name = "entity_id"))
    @Column(name = "tag")
    @OrderColumn(name = "tag_order")
    private List<String> tags = new ArrayList<>();

    // --- Explicit getters/setters --- (No Lombok)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    // ... etc
}
```

### Step 2 — Create the Repository
Place in `src/main/java/com/interviewmanager/repository/`

```java
package com.interviewmanager.repository;

import com.interviewmanager.domain.MyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MyEntityRepository extends JpaRepository<MyEntity, Long> {
    // derived query methods here
}
```

### Step 3 — Verify Schema
Run the app and check H2 console (`/h2-console`):
- Table exists with correct columns ✓
- Collection table exists (if `@ElementCollection`) ✓
- FK constraints present ✓

### Step 4 — Update CHANGELOG.md

## Approved Entity Map

| Entity | Table | Key Relationships |
|--------|-------|-------------------|
| `Question` | `question` | `@ManyToOne QuestionGroup`; `@ElementCollection hints` |
| `QuestionGroup` | `question_group` | `@OneToMany questions`; `@ManyToMany interviewers` |
| `Interviewer` | `interviewer` | `@ManyToMany questionGroups` (join: `interviewer_question_groups`) |
| `Interviewee` | `interviewee` | standalone |
| `InterviewSession` | `interview_session` | `@ManyToOne` interviewer, interviewee, questionGroup; `@OneToOne(mappedBy) feedback` |
| `Feedback` | `feedback` | `@OneToOne session` |

## Reference Files
- [domain-model.instructions.md](../instructions/domain-model.instructions.md)

## Checklist
- [ ] Entity in `com.interviewmanager.domain`
- [ ] Repository in `com.interviewmanager.repository`
- [ ] `@Column(columnDefinition = "TEXT")` on long strings
- [ ] `@Enumerated(EnumType.STRING)` on enum fields
- [ ] No Lombok
- [ ] H2 schema verified via console
- [ ] CHANGELOG.md updated
