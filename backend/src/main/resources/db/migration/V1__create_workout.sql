CREATE TABLE workout (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sport_type       VARCHAR(20)  NOT NULL
        CHECK (sport_type IN ('RUNNING', 'CYCLING', 'SWIMMING', 'WALKING', 'STRENGTH')),
    title            VARCHAR(100) NOT NULL,
    started_at       TIMESTAMPTZ  NOT NULL,
    duration_seconds INTEGER      NOT NULL CHECK (duration_seconds > 0),
    distance_meters  INTEGER      CHECK (distance_meters >= 0),
    notes            TEXT,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);