CREATE TABLE IF NOT EXISTS scores (
  mode TEXT NOT NULL CHECK (mode IN ('classic', 'endless')),
  name TEXT NOT NULL COLLATE NOCASE,
  players INTEGER NOT NULL CHECK (players IN (1, 2)),
  score INTEGER NOT NULL CHECK (score BETWEEN 1 AND 2000000),
  created_at TEXT NOT NULL,
  PRIMARY KEY (mode, players, name)
);

CREATE INDEX IF NOT EXISTS scores_top ON scores (mode, score DESC, created_at ASC);
