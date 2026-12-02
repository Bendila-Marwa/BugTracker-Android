import json, sqlite3, os
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
DB=os.environ.get('BUG_DB','issues.sqlite')
def connect():
 c=sqlite3.connect(DB); c.execute('CREATE TABLE IF NOT EXISTS issues (id TEXT PRIMARY KEY, body TEXT NOT NULL)'); return c
class Handler(BaseHTTPRequestHandler):
 def reply(self,status,data=None):
  self.send_response(status); self.send_header('Content-Type','application/json'); self.end_headers()
  if data is not None:self.wfile.write(json.dumps(data).encode())
 def do_GET(self):
  if self.path!='/issues':return self.reply(404)
  with connect() as c: self.reply(200,[json.loads(r[0]) for r in c.execute('SELECT body FROM issues')])
 def do_PUT(self):
  if not self.path.startswith('/issues/'):return self.reply(404)
  try:
   body=json.loads(self.rfile.read(int(self.headers['Content-Length']))); id=self.path.split('/')[-1]
   if body['id']!=id or not body['title'].strip() or not body['description'].strip():return self.reply(400)
   with connect() as c:c.execute('INSERT OR REPLACE INTO issues VALUES (?,?)',(id,json.dumps(body)))
   self.reply(204)
  except (ValueError,KeyError,TypeError,AttributeError):self.reply(400)
 def do_DELETE(self):
  if not self.path.startswith('/issues/'):return self.reply(404)
  with connect() as c:c.execute('DELETE FROM issues WHERE id=?',(self.path.split('/')[-1],))
  self.reply(204)
if __name__=='__main__':ThreadingHTTPServer(('0.0.0.0',8000),Handler).serve_forever()
