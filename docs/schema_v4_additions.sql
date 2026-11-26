-- Prototype only. Apply after v3; no PII or payload in AI consent table.
PRAGMA foreign_keys=ON;
CREATE TABLE ai_preferences(id INTEGER PRIMARY KEY CHECK(id=1), mode TEXT NOT NULL CHECK(mode IN ('OFF','LOCAL','REMOTE')), remote_enabled INTEGER NOT NULL DEFAULT 0 CHECK(remote_enabled IN (0,1)), CHECK(mode!='REMOTE' OR remote_enabled=1));
INSERT INTO ai_preferences VALUES(1,'OFF',0);
CREATE TABLE ai_consent_events(id TEXT PRIMARY KEY, provider_id TEXT NOT NULL, purpose_code TEXT NOT NULL, granted_at INTEGER NOT NULL, revoked_at INTEGER, CHECK(revoked_at IS NULL OR revoked_at>=granted_at));
CREATE TABLE release_gate_results(id TEXT PRIMARY KEY, gate_code TEXT NOT NULL, status TEXT NOT NULL CHECK(status IN ('NOT_RUN','PASS','FAIL','BLOCKED')), evidence_ref TEXT, CHECK(status!='PASS' OR (evidence_ref IS NOT NULL AND length(trim(evidence_ref))>0)));
