-- ============================================================
--  Plagiarism Case Management System
--  Mini Project -- DBMS Assignment
--  Tables: 4 (Roles, Users, Cases, Evidence)
-- ============================================================

CREATE DATABASE IF NOT EXISTS plagiarism_db;
USE plagiarism_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS Evidence, Cases, Users, Roles;
SET FOREIGN_KEY_CHECKS = 1;

DROP PROCEDURE IF EXISTS GetCasesByStatus;
DROP PROCEDURE IF EXISTS AddCase;
DROP FUNCTION IF EXISTS CountStudentCases;

-- ── TABLE 1: Roles ───────────────────────────────────────────
CREATE TABLE Roles (
    role_id   INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL UNIQUE
);

-- ── TABLE 2: Users ───────────────────────────────────────────
CREATE TABLE Users (
    user_id  INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(50)  NOT NULL,
    email    VARCHAR(100) NOT NULL,
    role_id  INT,
    FOREIGN KEY (role_id) REFERENCES Roles(role_id)
);

-- ── TABLE 3: Cases ───────────────────────────────────────────
CREATE TABLE Cases (
    case_id       INT PRIMARY KEY AUTO_INCREMENT,
    student_id    INT          NOT NULL,
    subject       VARCHAR(100) NOT NULL,
    description   TEXT,
    reported_date DATE         NOT NULL DEFAULT (CURDATE()),
    status        VARCHAR(30)  NOT NULL DEFAULT 'Reported'
                  CHECK (status IN ('Reported','Under Scrutiny',
                                    'Plagiarism Detected','Case Dismissed','Closed')),
    FOREIGN KEY (student_id) REFERENCES Users(user_id)
);

-- ── TABLE 4: Evidence ────────────────────────────────────────
CREATE TABLE Evidence (
    evidence_id INT PRIMARY KEY AUTO_INCREMENT,
    case_id     INT          NOT NULL,
    file_name   VARCHAR(255) NOT NULL,
    added_date  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (case_id) REFERENCES Cases(case_id)
);

-- ── INDEX (optimise case lookups by status) ──────────────────
CREATE INDEX idx_cases_status ON Cases(status);

-- ── VIEW: active cases with student name ─────────────────────
CREATE OR REPLACE VIEW ActiveCasesView AS
    SELECT c.case_id,
           u.username   AS student,
           u.email,
           c.subject,
           c.reported_date,
           c.status
    FROM   Cases c
    JOIN   Users u ON c.student_id = u.user_id
    WHERE  c.status NOT IN ('Closed','Case Dismissed');

-- ── STORED PROCEDURE: get cases by status ────────────────────
DELIMITER $$
CREATE PROCEDURE GetCasesByStatus(IN p_status VARCHAR(30))
BEGIN
    SELECT c.case_id, u.username, c.subject, c.reported_date, c.status
    FROM   Cases c
    JOIN   Users u ON c.student_id = u.user_id
    WHERE  c.status = p_status
    ORDER  BY c.reported_date DESC;
END$$
DELIMITER ;

-- ── STORED PROCEDURE: insert new case ────────────────────────
DELIMITER $$
CREATE PROCEDURE AddCase(IN p_student_id INT,
                         IN p_subject    VARCHAR(100),
                         IN p_desc       TEXT)
BEGIN
    INSERT INTO Cases(student_id, subject, description, reported_date, status)
    VALUES (p_student_id, p_subject, p_desc, CURDATE(), 'Reported');
END$$
DELIMITER ;

-- ── STORED FUNCTION: count cases for a student ───────────────
DELIMITER $$
CREATE FUNCTION CountStudentCases(p_student_id INT)
RETURNS INT DETERMINISTIC
BEGIN
    DECLARE total INT;
    SELECT COUNT(*) INTO total FROM Cases WHERE student_id = p_student_id;
    RETURN total;
END$$
DELIMITER ;

-- ── TRIGGER: prevent closing a case still Under Scrutiny ─────
DELIMITER $$
CREATE TRIGGER trg_validate_status
BEFORE UPDATE ON Cases
FOR EACH ROW
BEGIN
    IF OLD.status = 'Under Scrutiny' AND NEW.status = 'Closed' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Cannot close a case that is still Under Scrutiny.';
    END IF;
END$$
DELIMITER ;

-- ── SAMPLE DATA ──────────────────────────────────────────────
INSERT INTO Roles (role_name) VALUES ('Admin'), ('Student');

INSERT INTO Users (username, password, email, role_id) VALUES
('admin',         'admin123', 'admin@univ.edu',   1),
('aarav_student', 'aarav123', 'aarav@univ.edu',   2),
('rohan_student', 'rohan123', 'rohan@univ.edu',   2);

INSERT INTO Cases (student_id, subject, description, reported_date, status) VALUES
(2, 'Data Structures Assignment', 'Suspicious similarity with a GitHub repo.',       '2024-03-10', 'Reported'),
(2, 'OS Lab Report',              'Identical introduction paragraph found online.',   '2024-03-18', 'Under Scrutiny'),
(3, 'DBMS Mini Project',          'Code matches another student submission exactly.', '2024-04-02', 'Plagiarism Detected'),
(3, 'CN Assignment',              'Paraphrased Wikipedia sections without citation.', '2024-04-10', 'Case Dismissed');

INSERT INTO Evidence (case_id, file_name) VALUES
(1, 'github_link_comparison.pdf'),
(2, 'turnitin_report.pdf'),
(3, 'side_by_side_diff.png');
