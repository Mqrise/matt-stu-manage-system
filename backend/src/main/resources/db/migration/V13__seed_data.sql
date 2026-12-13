-- 演示种子数据：3 个教师账号、6 个学生账号、5 个班级、5 门课程、2 个学期、5 次开课及选课记录。
-- 管理员账号已由 V3 预置，这里不重复插入；所有账号密码统一为 123456（BCrypt 哈希沿用 V3）。
-- 全部采用「仅在不存在时插入」的写法，可在已有数据的开发库上重复执行而不报错。
-- 学期日期以 2026-2027 学年第一学期为「当前学期」，选课与成绩演示都围绕它；若当前日期落在该学期之外，
-- 学生端「可选开课」会自然变空，属于预期行为。
-- 关联口径：用于「取 id 关联」的 JOIN 一律带 deleted = 0，避免把软删除的账号/开课关联进来；
-- WHERE NOT EXISTS 守卫刻意不带 deleted = 0，因为各业务表唯一键覆盖软删除行，
-- 给守卫加过滤会在软删除数据存在时触发唯一键冲突，脚本就无法重复执行。

-- 1. 班级
INSERT INTO classroom (name, grade, head_teacher)
SELECT v.name, v.grade, v.head_teacher
FROM (SELECT '软件技术 2301' AS name, '2023' AS grade, '王建国' AS head_teacher
      UNION ALL SELECT '软件技术 2302', '2023', '李慧敏'
      UNION ALL SELECT '计算机应用 2301', '2023', '赵志强'
      UNION ALL SELECT '网络技术 2301', '2023', '陈晓燕'
      UNION ALL SELECT '大数据技术 2301', '2023', '周文博') v
WHERE NOT EXISTS (SELECT 1 FROM classroom c WHERE c.name = v.name);

-- 2. 教师账号
INSERT INTO user_account (username, password_hash, display_name, role, enabled)
SELECT v.username, '$2a$10$m4SrbocBYfRPKgvJgp5qsOnSaCM9LyoVBgW0/wrdsBYD923SE8Ssa', v.display_name, 'TEACHER', 1
FROM (SELECT 'teacher01' AS username, '王建国' AS display_name
      UNION ALL SELECT 'teacher02', '李慧敏'
      UNION ALL SELECT 'teacher03', '赵志强') v
WHERE NOT EXISTS (SELECT 1 FROM user_account u WHERE u.username = v.username);

-- 3. 学生账号
INSERT INTO user_account (username, password_hash, display_name, role, enabled)
SELECT v.username, '$2a$10$m4SrbocBYfRPKgvJgp5qsOnSaCM9LyoVBgW0/wrdsBYD923SE8Ssa', v.display_name, 'STUDENT', 1
FROM (SELECT 'student01' AS username, '张伟' AS display_name
      UNION ALL SELECT 'student02', '李娜'
      UNION ALL SELECT 'student03', '王强'
      UNION ALL SELECT 'student04', '刘洋'
      UNION ALL SELECT 'student05', '陈静'
      UNION ALL SELECT 'student06', '杨帆') v
WHERE NOT EXISTS (SELECT 1 FROM user_account u WHERE u.username = v.username);

-- 4. 学生档案（与上面的学生账号一对一绑定）
INSERT INTO student (student_no, name, gender, class_id, status, phone, enrollment_date, user_account_id)
SELECT v.student_no, v.name, v.gender, c.id, 'ACTIVE', v.phone, '2023-09-01', u.id
FROM (SELECT '20230101' AS student_no, '张伟' AS name, 'MALE' AS gender, '软件技术 2301' AS class_name,
             '13800000001' AS phone, 'student01' AS username
      UNION ALL SELECT '20230102', '李娜', 'FEMALE', '软件技术 2301', '13800000002', 'student02'
      UNION ALL SELECT '20230103', '王强', 'MALE', '软件技术 2302', '13800000003', 'student03'
      UNION ALL SELECT '20230104', '刘洋', 'FEMALE', '软件技术 2302', '13800000004', 'student04'
      UNION ALL SELECT '20230105', '陈静', 'FEMALE', '计算机应用 2301', '13800000005', 'student05'
      UNION ALL SELECT '20230106', '杨帆', 'MALE', '网络技术 2301', '13800000006', 'student06') v
JOIN classroom c ON c.name = v.class_name AND c.deleted = 0
JOIN user_account u ON u.username = v.username AND u.deleted = 0
WHERE NOT EXISTS (SELECT 1 FROM student s WHERE s.student_no = v.student_no);

-- 5. 课程
INSERT INTO course (code, name, credits)
SELECT v.code, v.name, v.credits
FROM (SELECT 'CS101' AS code, '程序设计基础' AS name, 4.0 AS credits
      UNION ALL SELECT 'CS102', '数据结构', 4.0
      UNION ALL SELECT 'CS103', '数据库原理', 3.0
      UNION ALL SELECT 'CS104', '计算机网络', 3.0
      UNION ALL SELECT 'CS105', '操作系统', 3.5) v
WHERE NOT EXISTS (SELECT 1 FROM course c WHERE c.code = v.code);

-- 6. 学期：一个历史学期（已出分）、一个当前学期（待录入）
INSERT INTO term (name, start_date, end_date)
SELECT v.name, v.start_date, v.end_date
FROM (SELECT '2025-2026 学年第二学期' AS name, '2026-02-23' AS start_date, '2026-07-10' AS end_date
      UNION ALL SELECT '2026-2027 学年第一学期', '2026-09-07', '2027-01-15') v
WHERE NOT EXISTS (SELECT 1 FROM term t WHERE t.name = v.name);

-- 7. 开课：历史学期 2 次、当前学期 3 次
INSERT INTO offering (course_id, term_id, teacher_id, capacity)
SELECT co.id, t.id, u.id, v.capacity
FROM (SELECT 'CS101' AS course_code, '2025-2026 学年第二学期' AS term_name, 'teacher01' AS username,
             40 AS capacity
      UNION ALL SELECT 'CS102', '2025-2026 学年第二学期', 'teacher02', 40
      UNION ALL SELECT 'CS101', '2026-2027 学年第一学期', 'teacher01', 40
      UNION ALL SELECT 'CS103', '2026-2027 学年第一学期', 'teacher02', 30
      UNION ALL SELECT 'CS104', '2026-2027 学年第一学期', 'teacher03', 30) v
JOIN course co ON co.code = v.course_code AND co.deleted = 0
JOIN term t ON t.name = v.term_name AND t.deleted = 0
JOIN user_account u ON u.username = v.username AND u.deleted = 0
WHERE NOT EXISTS (SELECT 1 FROM offering o
                  WHERE o.course_id = co.id AND o.term_id = t.id AND o.teacher_id = u.id);

-- 8. 选课：历史学期带成绩，当前学期成绩为 NULL（待录入）
INSERT INTO enrollment (student_id, offering_id, score)
SELECT s.id, o.id, v.score
FROM (SELECT '20230101' AS student_no, 'CS101' AS course_code, '2025-2026 学年第二学期' AS term_name,
             'teacher01' AS username, 88 AS score
      UNION ALL SELECT '20230102', 'CS101', '2025-2026 学年第二学期', 'teacher01', 92
      UNION ALL SELECT '20230103', 'CS101', '2025-2026 学年第二学期', 'teacher01', 76
      UNION ALL SELECT '20230101', 'CS102', '2025-2026 学年第二学期', 'teacher02', 85
      UNION ALL SELECT '20230104', 'CS102', '2025-2026 学年第二学期', 'teacher02', 90
      UNION ALL SELECT '20230101', 'CS101', '2026-2027 学年第一学期', 'teacher01', NULL
      UNION ALL SELECT '20230102', 'CS101', '2026-2027 学年第一学期', 'teacher01', NULL
      UNION ALL SELECT '20230105', 'CS101', '2026-2027 学年第一学期', 'teacher01', NULL
      UNION ALL SELECT '20230103', 'CS103', '2026-2027 学年第一学期', 'teacher02', NULL
      UNION ALL SELECT '20230106', 'CS104', '2026-2027 学年第一学期', 'teacher03', NULL) v
JOIN student s ON s.student_no = v.student_no AND s.deleted = 0
JOIN course co ON co.code = v.course_code AND co.deleted = 0
JOIN term t ON t.name = v.term_name AND t.deleted = 0
JOIN user_account u ON u.username = v.username AND u.deleted = 0
JOIN offering o ON o.course_id = co.id AND o.term_id = t.id AND o.teacher_id = u.id AND o.deleted = 0
WHERE NOT EXISTS (SELECT 1 FROM enrollment e WHERE e.student_id = s.id AND e.offering_id = o.id);
