import sqlite3, unittest
from pathlib import Path
ROOT=Path(__file__).parent
class Tests(unittest.TestCase):
 def setUp(self):
  self.db=sqlite3.connect(':memory:'); self.db.execute('PRAGMA foreign_keys=ON')
  for f in ['schema.sql','schema_v2_additions.sql','schema_v3_additions.sql']: self.db.executescript((ROOT/f).read_text())
  self.db.execute("INSERT INTO contacts(id,display_name,updated_at) VALUES('c','Synthetic',0)")
  self.db.execute("INSERT INTO messenger_channels VALUES('w',1,NULL)")
  self.db.execute("INSERT INTO message_jobs(id,channel_id,state) VALUES('j','w','DRAFT')")
  self.db.execute("INSERT INTO message_recipients VALUES('r','j','c','synthetic','test','DRAFT','key')")
 def tearDown(self): self.db.close()
 def test_integrity(self): self.assertEqual(self.db.execute('PRAGMA integrity_check').fetchone()[0],'ok')
 def test_claim_unique(self):
  self.db.execute("INSERT INTO dispatch_claims VALUES('r','hash',10,'CLAIMED')")
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("INSERT INTO dispatch_claims VALUES('r','hash',10,'CLAIMED')")
 def test_claim_status(self):
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("INSERT INTO dispatch_claims VALUES('r','hash',10,'SENT')")
 def test_approval_fk(self):
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("INSERT INTO approved_payloads VALUES('missing','hash',0)")
 def test_reminder_month(self):
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("INSERT INTO reminder_events VALUES('e','c','PERSIAN',NULL,13,1,'SKIP','UTC')")
 def test_reminder_unique(self):
  self.db.execute("INSERT INTO reminder_events VALUES('e','c','PERSIAN',NULL,1,1,'SKIP','UTC')")
  self.db.execute("INSERT INTO reminder_occurrences VALUES('e','2027-03-21','PENDING')")
  with self.assertRaises(sqlite3.IntegrityError): self.db.execute("INSERT INTO reminder_occurrences VALUES('e','2027-03-21','PENDING')")
 def test_vault_isolation(self):
  v=sqlite3.connect(':memory:'); v.executescript((ROOT/'vault_schema_prototype.sql').read_text()); v.execute("INSERT INTO vault_contacts VALUES('v','Synthetic',0)")
  self.assertIsNone(self.db.execute("SELECT name FROM sqlite_master WHERE name='vault_contacts'").fetchone()); v.close()
 def test_preserve_base(self): self.assertEqual(self.db.execute('SELECT display_name FROM contacts').fetchone()[0],'Synthetic')
if __name__=='__main__': unittest.main(verbosity=2)
