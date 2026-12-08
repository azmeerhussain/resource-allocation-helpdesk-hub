#!/usr/bin/env python3
# AI Contribution Weight: [100%] AI Generated / [0%] Human Refactored
# Tool: Claude (claude-opus-5-5), PA4 planning session (PA4/.ai_logs/pa4-session-log.md, PA4-05)
# Small API boundary fuzzer for PA4 (standard library only). For every JSON field of every write endpoint
# and every query filter it sends mutated values (negative and overflowing numbers, wrong types, oversized
# strings, null bytes, injection strings), plus malformed bodies, and records the status codes.
# Any 5xx is an unhandled server error and is written out with the exact request that caused it.
#   python3 fuzz.py <label> <base-url> <out-dir> [admin-token] [faculty-token]
# Tokens are never written to the output.
# Verification: executed in GitHub Actions (runs 47910985291, 47938723963) against both live stacks, and in the student's Codespace during the demo. Confidence: High.
# Human modifications: none (student did not edit this file).
# Human review: pending
import json, sys, urllib.request, urllib.error, collections, os

label, base, out = sys.argv[1], sys.argv[2].rstrip("/"), sys.argv[3]
admin = sys.argv[4] if len(sys.argv) > 4 else ""
faculty = sys.argv[5] if len(sys.argv) > 5 else ""
os.makedirs(out, exist_ok=True)

def call(method, path, body=None, token="", raw=None):
    data = raw if raw is not None else (json.dumps(body).encode() if body is not None else None)
    h = {"Content-Type": "application/json"}
    if token:
        h["Authorization"] = "Bearer " + token
    rq = urllib.request.Request(base + path, data=data, method=method, headers=h)
    try:
        with urllib.request.urlopen(rq, timeout=30) as r:
            return r.status, r.read().decode("utf-8", "replace")
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8", "replace")
    except Exception as e:  # connection reset etc. counts as a crash
        return 599, repr(e)[:200]

# --- real IDs to attack
# (ZAP's active scan may have deleted the seeded assets, so the fuzzer creates its own)
s, b = call("POST", "/api/v1/assets", {"name": "fuzz target", "category": "HARDWARE", "totalStock": 50,
            "availableStock": 50, "departmentProgram": "MET-CS", "courseId": "CS763-F26", "maxCheckoutDays": 7}, token=admin)
asset = json.loads(b)["id"]
s, b = call("POST", "/api/v1/assets/tickets", {"requesterName": "fuzz", "courseId": "CS763-F26",
            "items": [{"assetId": asset, "quantity": 1}]}, token=faculty)
ticket = json.loads(b).get("id", "00000000-0000-0000-0000-000000000000")

MUT = {
    "neg": -1, "int_min-1": -2147483649, "long_max+1": 9223372036854775808, "huge_float": 1e308,
    "zero": 0, "str_for_num": "abc", "null": None, "array": [], "object": {}, "bool": True,
    "long_string_10k": "A" * 10000, "null_byte": "x\u0000y", "sqli": "' OR '1'='1' --",
    "path": "../../../../etc/passwd", "format": "%s%s%n%x", "unicode": "‮\U0001F4A5￿",
    "crlf": "a\r\nINFO forged", "html": "<script>alert(1)</script>",
}
ASSET = {"name": "fuzz", "category": "HARDWARE", "totalStock": 5, "availableStock": 5, "departmentProgram": "MET-CS",
         "courseId": "CS763-F26", "labId": "LAB-SEC", "voucherBalance": 10.0, "licenseKey": "DEMO-FUZZ", "maxCheckoutDays": 7}
TICKET = {"requesterName": "fuzz", "courseId": "CS763-F26", "labId": "LAB-SEC", "projectName": "fuzz",
          "justification": "fuzz", "items": [{"assetId": asset, "quantity": 1, "voucherAmount": 1.0}]}
ITEM_FIELDS = ["assetId", "quantity", "voucherAmount"]
cases = []
for f in ASSET:
    for m, v in MUT.items():
        cases.append(("POST", "/api/v1/assets", dict(ASSET, **{f: v}), admin, f"asset.{f}={m}"))
        cases.append(("PUT", f"/api/v1/assets/{asset}", dict(ASSET, **{f: v}), admin, f"asset-update.{f}={m}"))
for f in TICKET:
    if f == "items":
        continue
    for m, v in MUT.items():
        cases.append(("POST", "/api/v1/assets/tickets", dict(TICKET, **{f: v}), faculty, f"ticket.{f}={m}"))
for f in ITEM_FIELDS:
    for m, v in MUT.items():
        it = dict(TICKET["items"][0], **{f: v})
        cases.append(("POST", "/api/v1/assets/tickets", dict(TICKET, items=[it]), faculty, f"ticket.items[0].{f}={m}"))
for m, v in MUT.items():
    cases.append(("PUT", f"/api/v1/assets/tickets/{ticket}", {"status": v}, admin, f"ticket-status={m}"))
    cases.append(("POST", f"/api/v1/assets/{asset}/return", {"allocationId": v}, admin, f"return.allocationId={m}"))
for q in ["status", "category", "departmentProgram", "courseId", "labId", "q", "page", "size"]:
    for m, v in {"neg": "-1", "huge": "99999999999999999999", "null_byte": "%00", "long": "A" * 5000,
                 "sqli": "%27%20OR%201%3D1--", "type": "abc"}.items():
        cases.append(("GET", f"/api/v1/assets?{q}={v}", None, faculty or admin, f"assets?{q}={m}"))
        cases.append(("GET", f"/api/v1/assets/tickets?{q}={v}", None, faculty or admin, f"tickets?{q}={m}"))
for p in ["not-a-uuid", "00000000-0000-0000-0000-000000000000", "%00", "..%2F..%2Fetc%2Fpasswd", "A" * 3000]:
    cases.append(("GET", f"/api/v1/assets/{p}", None, faculty or admin, f"path.assetId={p[:20]}"))
    cases.append(("GET", f"/api/v1/assets/tickets/{p}", None, faculty or admin, f"path.ticketId={p[:20]}"))
RAW = {"empty": b"", "not_json": b"{", "array": b"[]", "deep_nesting": b"[" * 5000 + b"]" * 5000,
       "big_1mb": json.dumps(dict(TICKET, justification="A" * 1_000_000)).encode(), "utf8_invalid": b"\xff\xfe{}"}
for m, raw in RAW.items():
    cases.append(("POST", "/api/v1/assets/tickets", raw, faculty, f"raw-body={m}"))
    cases.append(("POST", "/api/v1/assets", raw, admin, f"raw-body-asset={m}"))

codes = collections.Counter(); crashes = []
for method, path, body, tok, name in cases:
    if isinstance(body, bytes):
        st, txt = call(method, path, token=tok, raw=body)
    else:
        st, txt = call(method, path, body, token=tok)
    codes[st] += 1
    if st >= 500:
        crashes.append({"case": name, "method": method, "path": path[:200], "status": st, "response": txt[:200]})

summary = {"target": label, "base": base, "requests": len(cases), "status_codes": dict(sorted(codes.items())),
           "unhandled_5xx": len(crashes), "crashes": crashes}
json.dump(summary, open(os.path.join(out, "fuzz-results.json"), "w"), indent=2)
print(f"[{label}] {len(cases)} requests, status codes {dict(sorted(codes.items()))}, 5xx: {len(crashes)}")
for c in crashes[:40]:
    print(f"   5xx {c['status']} {c['case']}: {c['response'][:120]}")
