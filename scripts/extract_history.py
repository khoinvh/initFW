"""Copies the history/*.json files embedded in an Allure single-file report into a folder.

Allure gives every test a new id each time it builds a report, so History links only work if the
history comes from the same build as the report people open. This takes it from that report.

usage: python3 scripts/extract_history.py <report/index.html> <output-dir>
"""
import base64
import os
import re
import sys

report, out = sys.argv[1], sys.argv[2]
with open(report, encoding="utf-8") as f:
    html = f.read()

os.makedirs(out, exist_ok=True)
count = 0
for name, data in re.findall(r"d\(\s*['\"](history/[^'\"]+)['\"]\s*,\s*['\"]([A-Za-z0-9+/=]+)['\"]\s*\)", html):
    with open(os.path.join(out, os.path.basename(name)), "wb") as f:
        f.write(base64.b64decode(data))
    count += 1

if count == 0:
    sys.exit("No history found in " + report)
print("history: %d files -> %s" % (count, out))
