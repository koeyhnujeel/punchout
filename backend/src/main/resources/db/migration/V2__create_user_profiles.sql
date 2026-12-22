CREATE TABLE user_profiles (
    id                    BINARY(16)   NOT NULL,
    nickname              VARCHAR(24)  NOT NULL,
    industry              VARCHAR(32)  NULL, -- NULL = Prefer not to say 또는 아직 안 물음
    industry_answered_at  DATETIME(6)  NULL, -- NULL = 아직 안 물음
    time_zone             VARCHAR(64)  NOT NULL, -- IANA 이름 (America/New_York)
    work_start            TIME         NOT NULL, -- 현지 시각
    work_end              TIME         NOT NULL, -- 현지 시각. work_start보다 이르면 다음 날 퇴근
    workdays              TINYINT      NOT NULL, -- 비트마스크: 월=1, 화=2, 수=4 ... 일=64
    updated_at            DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_user_profiles_nickname (nickname),
    CONSTRAINT chk_user_profiles_nickname CHECK (
        REGEXP_LIKE(nickname, '^[A-Za-z0-9_.]{3,24}$')),
    CONSTRAINT chk_user_profiles_industry_answered CHECK (
        industry IS NULL OR industry_answered_at IS NOT NULL),
    CONSTRAINT chk_user_profiles_work_time CHECK (work_start <> work_end),
    CONSTRAINT chk_user_profiles_workdays CHECK (workdays BETWEEN 1 AND 127)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
