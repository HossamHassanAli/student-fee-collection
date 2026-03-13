-- Students Table Schema
-- This schema is auto-executed by Spring Boot with H2 database

CREATE SCHEMA IF NOT EXISTS public;

CREATE TABLE IF NOT EXISTS public.students (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    student_name    VARCHAR(100)    NOT NULL,
    grade           VARCHAR(20)     NOT NULL,
    mobile_number   VARCHAR(10)     NOT NULL,
    school_name     VARCHAR(200)    NOT NULL,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uk_students_mobile UNIQUE (mobile_number)
);

-- Indexs
CREATE INDEX IF NOT EXISTS idx_students_school ON public.students(school_name);
CREATE INDEX IF NOT EXISTS idx_students_grade ON public.students(grade);
CREATE INDEX IF NOT EXISTS idx_students_name ON public.students(student_name);
