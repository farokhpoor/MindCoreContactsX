"""SQLite conceptual schema checks; no Android or product logic tests."""
import sqlite3, pathlib, unittest
P=pathlib.Path(__file__).parent
class SchemaTests(unittest.TestCase):
 def setUp(self):
  self.c=sqlite3.connect(':memory:'); self.c.executescript((P/'schema.sql').read_text()); self.c.executescript((P/'schema_v2_additions.sql').read_text())
 def tearDown(self): self.c.close()
 def test_integrity(self):
  self.assertEqual(self.c.execute('pragma integrity_check').fetchone()[0],'ok'); self.assertEqual(self.c.execute('pragma foreign_key_check').fetchall(),[])
 def test_scan_state(self):
  with self.assertRaises(sqlite3.IntegrityError): self.c.execute("insert into scan_runs values('x','1','INVALID',0,null)")
 def test_scan_fk(self):
  with self.assertRaises(sqlite3.IntegrityError): self.c.execute("insert into scan_findings values('x','missing','missing','NAME','fp',null)")
 def test_import_unique(self):
  self.c.execute("insert into import_jobs values('j','CSV','STAGING','hash',0)"); self.c.execute("insert into import_rows values('r','j',1,'{}','VALID')")
  with self.assertRaises(sqlite3.IntegrityError): self.c.execute("insert into import_rows values('s','j',1,'{}','VALID')")
 def test_group_delete_no_contact_loss(self):
  self.c.execute("insert into contacts(id,updated_at) values('c',0)"); self.c.execute("insert into groups(id,name,kind) values('g','Group','MANUAL')"); self.c.execute("insert into group_members values('g','c')"); self.c.execute("delete from group_members where group_id='g'"); self.c.execute("delete from groups where id='g'"); self.assertEqual(self.c.execute('select count(*) from contacts').fetchone()[0],1)
 def test_preserve_base_data(self):
  c=sqlite3.connect(':memory:'); c.executescript((P/'schema.sql').read_text()); c.execute("insert into contacts(id,updated_at) values('c',0)"); c.executescript((P/'schema_v2_additions.sql').read_text()); self.assertEqual(c.execute('select id from contacts').fetchone()[0],'c'); c.close()
if __name__=='__main__': unittest.main(verbosity=2)
