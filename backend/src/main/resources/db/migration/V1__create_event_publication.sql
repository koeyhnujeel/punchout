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
