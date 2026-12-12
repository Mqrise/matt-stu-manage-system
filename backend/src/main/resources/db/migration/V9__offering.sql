-- 开课：某个学期为某门课程安排一位授课教师与选课容量，课程 + 学期 + 教师唯一。
CREATE TABLE offering (
    id         BIGINT   NOT NULL AUTO_INCREMENT,
    course_id  BIGINT   NOT NULL,
    term_id    BIGINT   NOT NULL,
    teacher_id BIGINT   NOT NULL,
    capacity   INT      NOT NULL,
    deleted    TINYINT  NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_term_teacher (course_id, term_id, teacher_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;
