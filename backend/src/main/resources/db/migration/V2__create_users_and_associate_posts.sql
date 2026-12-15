CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email),
    PRIMARY KEY (id)
);

ALTER TABLE posts
    ADD COLUMN author_id BIGINT NULL;

CREATE INDEX idx_posts_author_id ON posts(author_id);

ALTER TABLE posts
    ADD CONSTRAINT fk_posts_author
        FOREIGN KEY (author_id) REFERENCES users(id);
