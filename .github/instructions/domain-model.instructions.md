---
description: "Use when adding or modifying a JPA entity, repository, or domain enum. Covers @Column TEXT rules, @ElementCollection hints, cascade strategy, and no-Lombok policy."
applyTo: "src/main/java/**/domain/**/*.java"
---

# Domain Model Guardrails

## Entity Rules

1. **Long text fields** — always use `@Column(columnDefinition = "TEXT")`:
   ```java
   @Column(columnDefinition = "TEXT")
   private String problemDescription;
   ```

2. **Hint lists** — always use `@ElementCollection` with `@OrderColumn`:
   ```java
   @ElementCollection
   @CollectionTable(name = "question_hints", joinColumns = @JoinColumn(name = "question_id"))
   @Column(name = "hint")
   @OrderColumn(name = "hint_order")
   private List<String> hints = new ArrayList<>();
   ```

3. **ID strategy** — always `IDENTITY`, always `Long` (nullable):
   ```java
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;
   ```

4. **Enums** — always `@Enumerated(EnumType.STRING)`, never ORDINAL:
   ```java
   @Enumerated(EnumType.STRING)
   private SessionStatus status;
   ```

5. **No Lombok** — write explicit getters/setters/constructors. No `@Data`, `@Builder`, `@AllArgsConstructor`.

6. **Timestamps** — use `LocalDateTime`, never `Date` or `Timestamp`.

7. **Cascade policy** — follow the approved cascade map only:
   - `QuestionGroup → Question`: `CascadeType.ALL`, `orphanRemoval = true`
   - `InterviewSession → Feedback`: no cascade on session side; Feedback owns the FK
   - `Interviewer ↔ QuestionGroup`: no cascade (join table only)

8. **FetchType** — default to `LAZY` for all `@ManyToOne` and `@OneToMany`. Do not set `EAGER` without a documented reason.

## Repository Rules

- Extend `JpaRepository<Entity, Long>` only — not `CrudRepository`
- Custom query methods use Spring Data derived query names (no JPQL unless needed)
- Never put business logic in repositories

## Checklist Before Committing an Entity Change

- [ ] Long strings annotated with `@Column(columnDefinition = "TEXT")`
- [ ] No `javax.*` imports (must be `jakarta.*`)
- [ ] `@Enumerated(EnumType.STRING)` on all enum fields
- [ ] `FetchType.LAZY` on all associations
- [ ] No Lombok annotations
- [ ] Corresponding repository exists
- [ ] CHANGELOG.md updated
