-- 成绩：挂在选课记录上的可空成绩列，NULL 表示待录入；0 到 100 的整数由服务层与请求校验保证。
ALTER TABLE enrollment
    ADD COLUMN score INT NULL COMMENT '成绩，0 到 100 的整数，NULL 表示待录入' AFTER offering_id;
