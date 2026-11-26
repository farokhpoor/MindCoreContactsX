-- Prototype only: apply after schema.sql and schema_v2_additions.sql
PRAGMA foreign_keys=ON;
CREATE TABLE channel_capabilities(channel_id TEXT PRIMARY KEY REFERENCES messenger_channels(id), capability_json TEXT NOT NULL, verified_at INTEGER);
CREATE TABLE dispatch_claims(recipient_id TEXT PRIMARY KEY REFERENCES message_recipients(id), approval_hash TEXT NOT NULL, lease_until INTEGER NOT NULL, state TEXT NOT NULL CHECK(state IN ('CLAIMED','UNKNOWN','RELEASED')));
CREATE TABLE approved_payloads(recipient_id TEXT PRIMARY KEY REFERENCES message_recipients(id), payload_hash TEXT NOT NULL, approved_at INTEGER NOT NULL);
CREATE TABLE reminder_events(id TEXT PRIMARY KEY, contact_id TEXT NOT NULL REFERENCES contacts(id), calendar TEXT NOT NULL CHECK(calendar IN ('PERSIAN','GREGORIAN')), year INTEGER, month INTEGER NOT NULL CHECK(month BETWEEN 1 AND 12), day INTEGER NOT NULL CHECK(day BETWEEN 1 AND 31), leap_policy TEXT NOT NULL CHECK(leap_policy IN ('SKIP','LAST_DAY','NEXT_DAY')), timezone TEXT NOT NULL);
CREATE TABLE reminder_occurrences(event_id TEXT NOT NULL REFERENCES reminder_events(id), occurrence_date TEXT NOT NULL, state TEXT NOT NULL CHECK(state IN ('PENDING','NOTIFIED','CANCELLED')), PRIMARY KEY(event_id,occurrence_date));
CREATE TABLE scan_drafts(id TEXT PRIMARY KEY, state TEXT NOT NULL CHECK(state IN ('DRAFT','APPROVED','CANCELLED')), fields_json TEXT NOT NULL, created_at INTEGER NOT NULL);
CREATE INDEX idx_queue_job_state ON message_recipients(job_id,state);
