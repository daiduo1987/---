ALTER TABLE posts ADD COLUMN showcase VARCHAR(32);
ALTER TABLE posts ADD COLUMN sample_post BOOLEAN NOT NULL DEFAULT FALSE;
CREATE TABLE post_images (
  post_id BIGINT PRIMARY KEY,
  jpeg MEDIUMBLOB NOT NULL,
  FOREIGN KEY(post_id) REFERENCES posts(id)
);
CREATE TABLE post_marks (
  post_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  kind VARCHAR(12) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY(post_id, user_id, kind),
  FOREIGN KEY(post_id) REFERENCES posts(id),
  FOREIGN KEY(user_id) REFERENCES accounts(id)
);
CREATE INDEX marks_by_user ON post_marks(user_id,kind,created_at);
CREATE TABLE follows (
  fan BIGINT NOT NULL,
  creator BIGINT NOT NULL,
  PRIMARY KEY(fan,creator),
  FOREIGN KEY(fan) REFERENCES accounts(id),
  FOREIGN KEY(creator) REFERENCES accounts(id)
);
CREATE TABLE comments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  parent_id BIGINT,
  body VARCHAR(500) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(post_id) REFERENCES posts(id),
  FOREIGN KEY(user_id) REFERENCES accounts(id),
  FOREIGN KEY(parent_id) REFERENCES comments(id)
);
CREATE INDEX comments_thread ON comments(post_id,id);
CREATE TABLE user_behaviors (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  action_type VARCHAR(24) NOT NULL,
  post_id BIGINT,
  creator_id BIGINT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(user_id) REFERENCES accounts(id),
  FOREIGN KEY(post_id) REFERENCES posts(id),
  FOREIGN KEY(creator_id) REFERENCES accounts(id)
);
CREATE INDEX behaviors_user_time ON user_behaviors(user_id,created_at);
