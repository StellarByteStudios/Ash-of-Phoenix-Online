import glob, os
from odf.opendocument import load
from odf.text import H
from odf.table import Table

rows = []
for f in sorted(glob.glob("aop-source/Vorlagen-Dokumente/*.odt")):
    try:
        doc = load(f)
        headings = doc.getElementsByType(H)
        tables = doc.getElementsByType(Table)
        rows.append((os.path.basename(f), len(headings), len(tables)))
    except Exception as e:
        rows.append((os.path.basename(f), f"Fehler: {e}", "-"))

for r in rows:
    print(r)
