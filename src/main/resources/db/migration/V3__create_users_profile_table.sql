CREATE TABLE IF NOT EXISTS user_profiles (
    user_id            INTEGER PRIMARY KEY,
    date_of_birth      DATE,
    gender             VARCHAR(20) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    height_cm          NUMERIC(5,2),
    weight_kg          NUMERIC(5,2),

--     preferred_unit support switching between metric(km/h) and imperial unit(mph)
    preferred_unit     VARCHAR(20) NOT NULL DEFAULT 'METRIC' CHECK (preferred_unit IN ('METRIC', 'IMPERIAL')),
    timezone           VARCHAR(100) DEFAULT 'UTC',
    country            VARCHAR(100),

    created_at         TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT FK_UserProfile_User
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );
