CREATE DATABASE IF NOT EXISTS campus_job CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE campus_job;

CREATE TABLE IF NOT EXISTS campus_user (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('SEEKER', 'EMPLOYER') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS job (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    employer_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    company VARCHAR(100) NOT NULL,
    city VARCHAR(40) NOT NULL,
    type ENUM('INTERNSHIP', 'FULL_TIME') NOT NULL,
    salary_min INT NOT NULL,
    salary_max INT NOT NULL,
    description TEXT NOT NULL,
    status ENUM('OPEN', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employer_id) REFERENCES campus_user(id),
    CHECK (salary_min BETWEEN 0 AND 1000000 AND salary_max BETWEEN salary_min AND 1000000),
    INDEX idx_job_public (status, created_at DESC, id DESC),
    INDEX idx_job_owner (employer_id, created_at DESC, id DESC)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS resume (
    user_id BIGINT PRIMARY KEY,
    full_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    school VARCHAR(100) NOT NULL,
    major VARCHAR(100) NOT NULL,
    education VARCHAR(30) NOT NULL,
    summary TEXT NOT NULL,
    avatar_url VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES campus_user(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS avatar (
    filename VARCHAR(64) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES campus_user(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS favorite (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    UNIQUE (user_id, job_id),
    FOREIGN KEY (user_id) REFERENCES campus_user(id),
    FOREIGN KEY (job_id) REFERENCES job(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS application (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, job_id),
    FOREIGN KEY (user_id) REFERENCES campus_user(id),
    FOREIGN KEY (job_id) REFERENCES job(id)
) ENGINE=InnoDB;
