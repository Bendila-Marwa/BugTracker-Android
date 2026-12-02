import unittest, tempfile, subprocess, os, sys, time, urllib.request, urllib.error, json
class BackendTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  cls.tmp=tempfile.TemporaryDirectory();cls.proc=subprocess.Popen([sys.executable,'backend.py'],env={**os.environ,'BUG_DB':cls.tmp.name+'/test.sqlite'},stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
  for _ in range(50):
   try:urllib.request.urlopen('http://127.0.0.1:8000/issues',timeout=.2);break
   except OSError:time.sleep(.1)
 @classmethod
 def tearDownClass(cls):cls.proc.terminate();cls.proc.wait();cls.tmp.cleanup()
 def req(self,method,path,body=None):
  req=urllib.request.Request('http://127.0.0.1:8000'+path,data=None if body is None else json.dumps(body).encode(),method=method,headers={'Content-Type':'application/json'})
  try:
   with urllib.request.urlopen(req) as r:return r.status,r.read()
  except urllib.error.HTTPError as e:return e.code,e.read()
 def test_crud_and_idempotency(self):
  issue=dict(id='test-1',title='Login',description='Broken',priority='High',status='Open',creationDate=1,isDeleted=False)
  self.assertEqual(self.req('PUT','/issues/test-1',issue)[0],204)
  self.assertEqual(self.req('PUT','/issues/test-1',issue)[0],204)
  self.assertEqual(len(json.loads(self.req('GET','/issues')[1])),1)
  issue['status']='Closed';self.assertEqual(self.req('PUT','/issues/test-1',issue)[0],204)
  self.assertEqual(json.loads(self.req('GET','/issues')[1])[0]['status'],'Closed')
  self.assertEqual(self.req('DELETE','/issues/test-1')[0],204)
  self.assertEqual(json.loads(self.req('GET','/issues')[1]),[])
  self.assertEqual(self.req('DELETE','/issues/test-1')[0],204)
 def test_invalid_payload(self):
  self.assertEqual(self.req('PUT','/issues/bad',{'id':'bad','title':123,'description':'x'})[0],400)
if __name__=='__main__':unittest.main(verbosity=2)
