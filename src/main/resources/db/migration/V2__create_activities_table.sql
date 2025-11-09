CREATE TABLE IF NOT EXISTS activities
(
    id          INT AUTO_INCREMENT,
    description VARCHAR(100) NOT NULL,
    duration DOUBLE NOT NULL,
    calories    INT          NOT NULL,
    started     TIMESTAMP    NOT NULL,
    user_id     INT          NOT NULL,
    CONSTRAINT PK_Activities_ID PRIMARY KEY (id),
    CONSTRAINT FK_Activities_User FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);