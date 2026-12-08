CREATE TABLE IF NOT EXISTS pictures (
    id VARCHAR(36) PRIMARY KEY,
    owner_id VARCHAR(128) NOT NULL,
    filename VARCHAR(255) NOT NULL,
    description VARCHAR(120) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS picture_tags (
    picture_id VARCHAR(36) NOT NULL,
    tag VARCHAR(30) NOT NULL,
    PRIMARY KEY (picture_id, tag),
    FOREIGN KEY (picture_id) REFERENCES pictures(id) ON DELETE CASCADE
);
