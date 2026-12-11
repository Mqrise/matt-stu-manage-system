ALTER TABLE classroom
    ADD COLUMN grade        VARCHAR(20) NULL AFTER name,
    ADD COLUMN head_teacher VARCHAR(50) NULL AFTER grade;
