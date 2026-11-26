-- Separate database; SQLite here is schema prototype only. Production requires SQLCipher.
PRAGMA foreign_keys=ON;
CREATE TABLE vault_contacts(id TEXT PRIMARY KEY, display_name TEXT NOT NULL, created_at INTEGER NOT NULL);
CREATE TABLE vault_fields(id TEXT PRIMARY KEY, contact_id TEXT NOT NULL REFERENCES vault_contacts(id) ON DELETE CASCADE, kind TEXT NOT NULL, value TEXT NOT NULL);
