-- 탈퇴한 사용자는 프로필을 지우고 provider, sub를 비운 익명 행으로 남는다
CREATE TABLE users (
    id          BINARY(16)   NOT NULL,
    role        VARCHAR(20)  NOT NULL,
    provider    VARCHAR(20)  NULL,
    sub         VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NULL, -- 대소문자를 구분하는 식별자
    profile_id  BINARY(16)   NULL,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    deleted_at  DATETIME(6)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_provider_sub (provider, sub),
    UNIQUE KEY uq_users_profile (profile_id),
    CONSTRAINT fk_users_profile FOREIGN KEY (profile_id) REFERENCES user_profiles (id),
    CONSTRAINT chk_users_provider_sub CHECK (
        (provider IS NULL) = (sub IS NULL)),
    CONSTRAINT chk_users_profile CHECK (
        (deleted_at IS NULL) = (profile_id IS NOT NULL)),
    CONSTRAINT chk_users_deleted_anonymous CHECK (
        (deleted_at IS NULL) = (sub IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
