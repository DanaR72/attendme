package com.attendme.unit;

import com.attendme.entity.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

final class TestData {

    static final ZoneId ZONE = ZoneId.systemDefault();
    static final LocalDateTime OPENED_AT = LocalDateTime.of(2026, 11, 18, 8, 0, 0);

    private TestData() {
    }

    static Course course() {
        return new Course(1L, "CS3809", "نظم تنفيذ البرمجيات", 25);
    }

    static User instructor(long id) {
        return new User(id, "90000000" + id, "د. محاضر " + id, "instructor" + id + "@attendme.local", "hash", Role.INSTRUCTOR);
    }

    static User student(long id) {
        return new User(id, "4461000" + String.format("%02d", id), "طالب " + id, "s" + id + "@attendme.local", "hash", Role.STUDENT);
    }

    static Section section(long id, User instructor) {
        return new Section(id, course(), instructor, "1", "الفصل الأول 2026");
    }

    static Session openSession(long id, Section section, String code) {
        return new Session(id, section, OPENED_AT, 10, code);
    }

    static Clock clockAt(int minutes, int seconds) {
        return Clock.fixed(OPENED_AT.plusMinutes(minutes).plusSeconds(seconds).atZone(ZONE).toInstant(), ZONE);
    }
}
