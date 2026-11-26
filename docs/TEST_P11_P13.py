import sqlite3, unittest
from pathlib import Path
ROOT=Path(__file__).parent
class Tests(unittest.TestCase):
 def setUp(self):
  self.db=sqlite3.connect(':memory:'); self.db.execute('PRAGMA foreign_keys=ON')
  for f in ('schema.sql','schema_v2_additions.sql','schema_v3_additions.sql','schema_v4_additions.sql'): self.db.executescript((ROOT/f).read_text())
 def tearDown(self): self.db.close()
 def test_default_off(self): self.assertEqual(self.db.execute('SELECT mode,remote_enabled FROM ai_preferences').fetchone(),('OFF',0))
 def test_remote_requires_flag(self):
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("UPDATE ai_preferences SET mode='REMOTE'")
 def test_invalid_mode(self):
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("UPDATE ai_preferences SET mode='INVALID'")
 def test_revocation_order(self):
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("INSERT INTO ai_consent_events VALUES('a','mock','test',10,9)")
 def test_evidence_required(self):
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("INSERT INTO release_gate_results VALUES('a','G1','PASS',NULL)")
 def test_gate_not_run(self):
  self.db.execute("INSERT INTO release_gate_results VALUES('a','G1','NOT_RUN',NULL)")
  self.assertEqual(self.db.execute('SELECT status FROM release_gate_results').fetchone()[0],'NOT_RUN')
 def test_integrity(self): self.assertEqual(self.db.execute('PRAGMA integrity_check').fetchone()[0],'ok')
 def test_migration_preservation(self):
  db=sqlite3.connect(':memory:')
  for f in ('schema.sql','schema_v2_additions.sql','schema_v3_additions.sql'): db.executescript((ROOT/f).read_text())
  db.execute("INSERT INTO contacts(id,display_name,updated_at) VALUES('x','Synthetic',0)")
  db.executescript((ROOT/'schema_v4_additions.sql').read_text()); self.assertEqual(db.execute('SELECT display_name FROM contacts').fetchone()[0],'Synthetic'); db.close()
if __name__=='__main__': unittest.main(verbosity=2)
