-- Spring Modulith 이벤트 발행 기록 (spring-modulith-events-jpa 2.2의 JpaEventPublication과 일치해야 함)
CREATE TABLE event_publication (
    id                      BINARY(16)   NOT NULL,
    publication_date        DATETIME(6)  NOT NULL,
    listener_id             VARCHAR(512) NOT NULL,
    serialized_event        TEXT         NOT NULL,
    event_type              VARCHAR(512) NOT NULL,
    completion_date         DATETIME(6)  NULL,
    last_resubmission_date  DATETIME(6)  NULL,
    completion_attempts     INT          NOT NULL,
    status                  VARCHAR(20)  NULL,
    PRIMARY KEY (id),
    KEY idx_event_publication_completion_date (completion_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE user_profiles (
    id          BINARY(16)   NOT NULL,
    nickname    VARCHAR(24)  NOT NULL,
    industry    VARCHAR(32)  NULL, -- NULL = Prefer not to say
    city        VARCHAR(32)  NULL, -- NULL = Prefer not to say
    time_zone   VARCHAR(64)  NOT NULL, -- IANA 이름 (America/New_York)
    work_start  TIME         NOT NULL, -- 현지 시각
    work_end    TIME         NOT NULL, -- 현지 시각. work_start보다 이르면 다음 날 퇴근
    workdays    TINYINT      NOT NULL, -- 비트마스크: 월=1, 화=2, 수=4 ... 일=64
    updated_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_user_profiles_nickname (nickname),
    CONSTRAINT chk_user_profiles_nickname CHECK (
        REGEXP_LIKE(nickname, '^[A-Za-z0-9_.]{3,24}$')),
    CONSTRAINT chk_user_profiles_work_time CHECK (work_start <> work_end),
    CONSTRAINT chk_user_profiles_workdays CHECK (workdays BETWEEN 1 AND 127)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 탈퇴한 사용자는 프로필을 지우고 익명 행으로 남는다
CREATE TABLE users (
    id          BINARY(16)   NOT NULL,
    role        VARCHAR(20)  NOT NULL,
    profile_id  BINARY(16)   NULL,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    deleted_at  DATETIME(6)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_profile (profile_id),
    CONSTRAINT fk_users_profile FOREIGN KEY (profile_id) REFERENCES user_profiles (id),
    CONSTRAINT chk_users_profile CHECK (
        (deleted_at IS NULL) = (profile_id IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 로그인 식별자는 auth 모듈이 맡는다. 탈퇴하면 이 행을 지워 구글 계정과의 연결을 끊는다
CREATE TABLE social_accounts (
    id          BINARY(16)   NOT NULL,
    user_id     BINARY(16)   NOT NULL, -- users.id. 모듈이 달라 FK는 두지 않는다
    provider    VARCHAR(20)  NOT NULL,
    sub         VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL, -- 대소문자를 구분하는 식별자
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_social_accounts_provider_sub (provider, sub),
    UNIQUE KEY uq_social_accounts_user_provider (user_id, provider)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
