CREATE TABLE posts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  category VARCHAR(30) NOT NULL,
  title VARCHAR(160) NOT NULL,
  body TEXT NOT NULL,
  author VARCHAR(64) NOT NULL,
  published_at TIMESTAMP NOT NULL
);
CREATE INDEX posts_latest ON posts(published_at, id);
CREATE INDEX posts_category_latest ON posts(category,published_at,id);
