import glob, os
from odf.opendocument import load
from odf.text import H, P
from odf.table import Table, TableRow, TableCell
from odf import teletype

def inspect_odt(path):
    print(f"\n=== ODT: {os.path.basename(path)} ===")
    try:
        doc = load(path)
    except Exception as e:
        print(f"  Ladefehler: {e}")
        return
    headings = doc.getElementsByType(H)
    print(f"  Anzahl Überschriften: {len(headings)}")
    count = 0
    for h in headings:
        lvl = h.getAttribute("outlinelevel") or "?"
        txt = teletype.extractText(h).strip()
        if txt:
            print(f"  [H{lvl}] {txt[:90]}")
            count += 1
        if count > 60:
            print("  ...(gekürzt)")
            break
    tables = doc.getElementsByType(Table)
    print(f"  Anzahl Tabellen: {len(tables)}")
    if tables:
        rows = tables[0].getElementsByType(TableRow)
        if rows:
            cells = rows[0].getElementsByType(TableCell)
            header = [teletype.extractText(c).strip() for c in cells]
            print(f"  Erste Tabelle, Kopfzeile: {header}")

for f in sorted(glob.glob("aop-source/Vorlagen-Dokumente/*.odt")):
    inspect_odt(f)
