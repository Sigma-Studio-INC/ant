CREATE TABLE user_identities (
    provider         TEXT NOT NULL,
    provider_subject TEXT NOT NULL,
    user_id          UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    linked_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (provider, provider_subject)
);
CREATE INDEX idx_user_identities_user ON user_identities (user_id);

INSERT INTO user_identities (provider, provider_subject, user_id, linked_at)
SELECT 'unity_ugs', ugs_sub, id, created_at
FROM users;

CREATE TABLE user_profiles (
    user_id    UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    nickname   TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO user_profiles (user_id, nickname)
SELECT id, nickname FROM users;

ALTER TABLE users ADD COLUMN status TEXT NOT NULL DEFAULT 'active';

ALTER TABLE users DROP COLUMN ugs_sub;
ALTER TABLE users DROP COLUMN nickname;
