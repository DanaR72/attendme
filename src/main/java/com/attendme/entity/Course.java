package com.attendme.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String title;

    @Column(name = "absence_limit_pct", nullable = false)
    private Integer absenceLimitPct = 25;

    public Course() {
    }

    public Course(Long id, String code, String title, Integer absenceLimitPct) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.absenceLimitPct = absenceLimitPct;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getAbsenceLimitPct() { return absenceLimitPct; }
    public void setAbsenceLimitPct(Integer absenceLimitPct) { this.absenceLimitPct = absenceLimitPct; }
}
