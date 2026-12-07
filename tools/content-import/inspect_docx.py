import sys, glob, os
from docx import Document

def inspect_docx(path):
    print(f"\n=== DOCX: {os.path.basename(path)} ===")
    doc = Document(path)
    heads = 0
    for p in doc.paragraphs:
        if p.style.name.startswith("Heading") or p.style.name == "Title":
            print(f"  [{p.style.name}] {p.text[:80]}")
            heads += 1
            if heads > 40: 
                print("  ...(gekürzt)")
                break
    print(f"  Tabellenanzahl: {len(doc.tables)}")
    if doc.tables:
        t = doc.tables[0]
        print(f"  Beispieltabelle Spalten: {[c.text for c in t.rows[0].cells]}")

for f in glob.glob("aop-source/Vorlagen-Dokumente/*.docx"):
    try:
        inspect_docx(f)
    except Exception as e:
        print(f"Fehler bei {f}: {e}")
