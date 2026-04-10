CREATE TABLE IF NOT EXISTS app_user (
    id VARCHAR(64) PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    email VARCHAR(128) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    status VARCHAR(16) NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS auth_token (
    token VARCHAR(128) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS task (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    pickup_location VARCHAR(255) NOT NULL,
    pickup_code VARCHAR(64) NOT NULL,
    delivery_location VARCHAR(255) NOT NULL,
    contact VARCHAR(255) NOT NULL,
    deadline DATETIME NOT NULL,
    reward DECIMAL(10, 2) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(16) NOT NULL,
    publisher_id VARCHAR(64) NOT NULL,
    publisher_name VARCHAR(64) NOT NULL,
    assignee_id VARCHAR(64) NULL,
    assignee_name VARCHAR(64) NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    completed_at DATETIME NULL
);

CREATE TABLE IF NOT EXISTS app_notification (
    id VARCHAR(64) PRIMARY KEY,
    content VARCHAR(500) NOT NULL,
    publish_at DATETIME NOT NULL,
    created_by_id VARCHAR(64) NOT NULL,
    created_by_name VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS faq_entry (
    id VARCHAR(64) PRIMARY KEY,
    question VARCHAR(500) NOT NULL,
    answer VARCHAR(1000) NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS feedback_issue (
    id VARCHAR(64) PRIMARY KEY,
    content VARCHAR(500) NOT NULL,
    created_by_id VARCHAR(64) NOT NULL,
    created_by_name VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL,
    status VARCHAR(16) NOT NULL,
    reply VARCHAR(1000) NULL,
    replied_at DATETIME NULL,
    replied_by_id VARCHAR(64) NULL,
    replied_by_name VARCHAR(64) NULL,
    added_to_faq BIT NOT NULL DEFAULT 0
);
