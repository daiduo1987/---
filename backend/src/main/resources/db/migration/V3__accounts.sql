CREATE TABLE accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(32) NOT NULL UNIQUE,
    nickname VARCHAR(24) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    active_login VARCHAR(36),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

ALTER TABLE posts ADD COLUMN author_id BIGINT NULL;
ALTER TABLE posts ADD CONSTRAINT fk_posts_account FOREIGN KEY (author_id) REFERENCES accounts(id);
CREATE INDEX posts_author_latest ON posts(author_id, published_at, id);
