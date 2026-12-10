CREATE TABLE IF NOT EXISTS users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    university_id  VARCHAR(20)  NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    role           ENUM('STUDENT','INSTRUCTOR','ADMIN') NOT NULL,
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT uq_users_university_id UNIQUE (university_id)
);

CREATE TABLE IF NOT EXISTS courses (
    course_id          INT AUTO_INCREMENT PRIMARY KEY,
    code               VARCHAR(10)  NOT NULL,
    title              VARCHAR(120) NOT NULL,
    absence_limit_pct  INT NOT NULL DEFAULT 25,
    CONSTRAINT uq_courses_code UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS sections (
    section_id     INT AUTO_INCREMENT PRIMARY KEY,
    course_id      INT NOT NULL,
    instructor_id  INT NOT NULL,
    section_no     VARCHAR(10) NOT NULL,
    term           VARCHAR(20) NOT NULL,
    CONSTRAINT fk_sections_course FOREIGN KEY (course_id) REFERENCES courses(course_id),
    CONSTRAINT fk_sections_instructor FOREIGN KEY (instructor_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id  INT AUTO_INCREMENT PRIMARY KEY,
    student_id     INT NOT NULL,
    section_id     INT NOT NULL,
    enrolled_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_enrollment UNIQUE (student_id, section_id),
    CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES users(user_id),
    CONSTRAINT fk_enrollments_section FOREIGN KEY (section_id) REFERENCES sections(section_id)
);

CREATE TABLE IF NOT EXISTS sessions (
    session_id      INT AUTO_INCREMENT PRIMARY KEY,
    section_id      INT NOT NULL,
    opened_at       DATETIME NOT NULL,
    closed_at       DATETIME NULL,
    late_after_min  INT NOT NULL DEFAULT 10,
    session_code    CHAR(6) NOT NULL,
    status          ENUM('OPEN','CLOSED') NOT NULL DEFAULT 'OPEN',
    CONSTRAINT fk_sessions_section FOREIGN KEY (section_id) REFERENCES sections(section_id)
);

CREATE TABLE IF NOT EXISTS attendance_logs (
    log_id         INT AUTO_INCREMENT PRIMARY KEY,
    session_id     INT NOT NULL,
    student_id     INT NOT NULL,
    status         ENUM('PRESENT','LATE','ABSENT') NOT NULL,
    checked_in_at  DATETIME NULL,
    CONSTRAINT uq_attendance UNIQUE (session_id, student_id),
    CONSTRAINT fk_logs_session FOREIGN KEY (session_id) REFERENCES sessions(session_id),
    CONSTRAINT fk_logs_student FOREIGN KEY (student_id) REFERENCES users(user_id)
);
