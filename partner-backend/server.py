"""Test webhook receiver. Run: WEBHOOK_SECRET=... python3 server.py
Not included: token exchange, app-facing API, a real database."""
import hashlib, hmac, json, os
from http.server import BaseHTTPRequestHandler, HTTPServer

SECRET = os.environ["WEBHOOK_SECRET"].encode()
seen, cards = set(), {}

class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        raw = self.rfile.read(int(self.headers.get("Content-Length", 0)))
        sig = (self.headers.get("X-VetInstant-Signature") or "").lower()
        if not hmac.compare_digest(hmac.new(SECRET, raw, hashlib.sha256).hexdigest().encode(), sig.encode()):
            return self.reply(401)
        try:
            card = json.loads(raw)
            event, pet = card["event_id"], card["vetinstant_pet_id"]
        except (ValueError, KeyError, TypeError):
            return self.reply(400)
        if event not in seen:
            if card.get("event_type") == "connection.revoked":
                cards.pop(pet, None)
            else:
                cards[pet] = card
            seen.add(event)
        self.reply(200)

    def reply(self, code):
        self.send_response(code)
        self.end_headers()

if __name__ == "__main__":
    HTTPServer(("127.0.0.1", 8000), Handler).serve_forever()
