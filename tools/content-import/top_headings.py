import glob
from odf.opendocument import load
from odf.text import H
from odf import teletype

targets = ["Klassen.odt", "Rassen.odt", "Kreaturen und Sonstige Wesen.odt", "Gegenstände.odt", "Grund Mechanics.odt"]
for name in targets:
    path = f"aop-source/Vorlagen-Dokumente/{name}"
    doc = load(path)
    print(f"\n=== {name} (Top-Level-Überschriften, outline-level 1-2) ===")
    for h in doc.getElementsByType(H):
        lvl = h.getAttribute("outlinelevel")
        if lvl in ("1", "2"):
            txt = teletype.extractText(h).strip()
            if txt:
                print(f"  [{lvl}] {txt[:60]}")
