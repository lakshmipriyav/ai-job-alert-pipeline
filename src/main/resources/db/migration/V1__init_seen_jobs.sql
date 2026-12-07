CREATE TABLE IF NOT EXISTS seen_jobs (
    job_id          VARCHAR(255) PRIMARY KEY,
    title           VARCHAR(255) NOT NULL,
    company         VARCHAR(255),
    location        VARCHAR(255),
    url             TEXT NOT NULL,
    match_score     INTEGER,
    german_ok       BOOLEAN DEFAULT FALSE,
    ai_reason       TEXT,
    alert_sent      BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Speeds up queries when reviewing recent high-scoring matches
CREATE INDEX IF NOT EXISTS idx_seen_jobs_created_at
    ON seen_jobs (created_at DESC);

CREATE INDEX IF NOT EXISTS idx_seen_jobs_match_score
    ON seen_jobs (match_score DESC)
    WHERE alert_sent = TRUE;