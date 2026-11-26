-- Apply after schema.sql; design prototype, not a Room migration.
PRAGMA foreign_keys=ON;
CREATE TABLE scan_runs(id TEXT PRIMARY KEY, rule_version TEXT NOT NULL, state TEXT NOT NULL CHECK(state IN('RUNNING','COMPLETED','CANCELLED','FAILED')), started_at INTEGER NOT NULL, finished_at INTEGER);
CREATE TABLE scan_findings(id TEXT PRIMARY KEY, scan_id TEXT NOT NULL REFERENCES scan_runs(id), contact_id TEXT NOT NULL REFERENCES contacts(id), kind TEXT NOT NULL, fingerprint TEXT NOT NULL, proposal_json TEXT, UNIQUE(scan_id,contact_id,kind,fingerprint));
CREATE TABLE operation_steps(id TEXT PRIMARY KEY, operation_id TEXT NOT NULL REFERENCES operation_journal(id), ordinal INTEGER NOT NULL CHECK(ordinal>=0), state TEXT NOT NULL CHECK(state IN('PLANNED','STARTED','APPLIED','VERIFIED','UNKNOWN','CONFLICT','COMPENSATED')), before_fingerprint TEXT NOT NULL, after_fingerprint TEXT, UNIQUE(operation_id,ordinal));
CREATE TABLE saved_filters(id TEXT PRIMARY KEY, name TEXT NOT NULL, rule_version INTEGER NOT NULL, rule_json TEXT NOT NULL);
CREATE TABLE import_jobs(id TEXT PRIMARY KEY, format TEXT NOT NULL CHECK(format IN('VCF','CSV','XLSX','JSON')), state TEXT NOT NULL, source_hash TEXT NOT NULL, created_at INTEGER NOT NULL);
CREATE TABLE import_rows(id TEXT PRIMARY KEY, job_id TEXT NOT NULL REFERENCES import_jobs(id), row_no INTEGER NOT NULL CHECK(row_no>=1), payload_json TEXT NOT NULL, state TEXT NOT NULL, UNIQUE(job_id,row_no));
CREATE TABLE export_jobs(id TEXT PRIMARY KEY, format TEXT NOT NULL CHECK(format IN('VCF','CSV','XLSX','JSON')), state TEXT NOT NULL, created_at INTEGER NOT NULL, output_hash TEXT);
CREATE INDEX idx_scan_contact ON scan_findings(contact_id);
CREATE INDEX idx_import_state ON import_rows(job_id,state);
CREATE INDEX idx_group_member_contact ON group_members(contact_id);
