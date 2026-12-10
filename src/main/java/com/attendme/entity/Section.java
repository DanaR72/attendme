package com.attendme.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "sections")
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "section_id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    @ManyToOne(optional = false)
    @JoinColumn(name = "instructor_id")
    private User instructor;

    @Column(name = "section_no", nullable = false)
    private String sectionNo;

    @Column(nullable = false)
    private String term;

    public Section() {
    }

    public Section(Long id, Course course, User instructor, String sectionNo, String term) {
        this.id = id;
        this.course = course;
        this.instructor = instructor;
        this.sectionNo = sectionNo;
        this.term = term;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public User getInstructor() { return instructor; }
    public void setInstructor(User instructor) { this.instructor = instructor; }
    public String getSectionNo() { return sectionNo; }
    public void setSectionNo(String sectionNo) { this.sectionNo = sectionNo; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public String label() {
        return course.getCode() + " – شعبة " + sectionNo;
    }
}
