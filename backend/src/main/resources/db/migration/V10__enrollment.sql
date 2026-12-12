-- 选课：学生与开课的唯一组合，成绩列由后续工单追加；唯一键覆盖软删除行。
CREATE TABLE enrollment (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    student_id  BIGINT   NOT NULL,
    offering_id BIGINT   NOT NULL,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_offering (student_id, offering_id),
    KEY idx_enrollment_offering_id (offering_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;
