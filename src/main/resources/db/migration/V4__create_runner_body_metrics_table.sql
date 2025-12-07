CREATE TABLE IF NOT EXISTS runner_body_metrics
(
    user_id INTEGER PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    height_cm NUMERIC(5,2),
    weight_kg NUMERIC(5,2),
    body_fat_pct NUMERIC(5,2),
    gender VARCHAR(10) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    profile_bio TEXT,
    primary_club VARCHAR(100),
    location VARCHAR(255),
    heart_rate INTEGER,
    date_of_birth DATE,

    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
    );