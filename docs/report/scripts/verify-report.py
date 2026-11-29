"""Check the final report structure and make contact sheets from project figures."""
from collections import Counter
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET
from zipfile import ZipFile

from docx import Document
from PIL import Image, ImageDraw, ImageOps

report = Path(__file__).resolve().parents[1]
repo = report.parents[1]
qa = repo / "docs/qa/REPORT-01"
source = (report / "BAO_CAO_TONG_HOP.md").read_text(encoding="utf-8")
headings = [f"CHƯƠNG {i}" for i in range(1,6)] + ["TÀI LIỆU THAM KHẢO","PHỤ LỤC"]
sections = (
    "1.1 1.2 1.3 1.4 1.5 2.1 2.2 2.3 2.4 3.1 3.1.1 3.1.2 3.2 3.2.1 3.2.2 "
    "3.2.3 3.3 3.4 3.5 3.5.1 3.5.1.1 3.5.1.2 3.5.2 4.1 4.2 4.3 5.1 5.2 5.3 5.4 5.5 5.6"
).split()
for heading in headings + sections:
    assert re.search(r"^#{1,4} "+re.escape(heading)+r"(?:[. ]|$)",source,re.M), heading
assert not re.search(r"\{\{[A-Z_]+\}\}|Error! Bookmark not defined", source)
sets={}
for label,pattern,count in (
        ("UC",r"^### (UC-\d{3})\.",41),("TC",r"^#### (TC-\d{3})$",57),
        ("MH",r"^### (MH-\d{3})\.",36),("FR",r"^\| (FR-\d{3}) \|",22),
        ("NFR",r"^\| (NFR-\d{3}) \|",7)):
    tokens=re.findall(pattern,source,re.M)
    occurrence=Counter(tokens)
    assert len(occurrence)==count, (label,len(occurrence))
    if label in ("UC","TC","MH"):
        assert max(occurrence.values())==1
    sets[label]=set(tokens)
for label in sets:
    unknown=set(re.findall(r"\b"+label+r"-\d{3}\b",source))-sets[label]
    assert not unknown, (label,unknown)
figures=re.findall(r"^!\[(Hình \d+\.\d+)\. (.*?)\]\(([^)]+)\)$",source,re.M)
tables=re.findall(r"^\*\*(Bảng \d+\.\d+)\.",source,re.M)
assert len({item[0] for item in figures})==101
assert len(tables)==len(set(tables))
for _,_,relative in figures:
    picture=report/relative
    with Image.open(picture) as bitmap:
        bitmap.verify()
    if "diagrams/" in relative:
        root=ET.parse(picture.with_suffix(".svg")).getroot()
        assert root.get("viewBox") and root.get("role")=="img"

word_file=report/"BAO_CAO_TONG_HOP.docx"
word=Document(word_file)
assert len(word.inline_shapes)==len(figures), "Embedded figure count"
assert any(p.style.name=="Heading 4" and p.text.startswith("3.5.1.1") for p in word.paragraphs)
assert any(p.style.name=="Heading 4" and p.text.startswith("3.5.1.2") for p in word.paragraphs)
assert word.styles["Normal"].font.name=="Times New Roman"
assert abs(word.sections[0].page_width.cm-21)<0.01
with ZipFile(word_file) as package:
    assert package.testzip() is None
    document_xml=package.read("word/document.xml").decode()
    assert "Error! Bookmark not defined" not in document_xml
    assert document_xml.count("TOC ")>=3
    assert all(abs(a-b)<0.01 for a,b in zip(
        (word.sections[0].left_margin.cm,word.sections[0].right_margin.cm,
         word.sections[0].top_margin.cm,word.sections[0].bottom_margin.cm),(3.5,2,3,3)))

def contact_sheet(output, paths, cell=(300,210), columns=3):
    rows=(len(paths)+columns-1)//columns
    sheet=Image.new("RGB",(columns*cell[0],rows*cell[1]),"white")
    draw=ImageDraw.Draw(sheet)
    for i,path in enumerate(paths):
        x=(i%columns)*cell[0]
        y=(i//columns)*cell[1]
        with Image.open(path) as art:
            thumb=ImageOps.contain(art.convert("RGB"),(cell[0]-14,cell[1]-24))
        sheet.paste(thumb,(x+(cell[0]-thumb.width)//2,y+3))
        draw.text((x+10,y+cell[1]-17),path.stem,fill="black")
    sheet.save(output,optimize=True)

contact_sheet(qa/"screens-contact.png", sorted((report/"assets/screenshots").glob("*.png")))
contact_sheet(qa/"diagrams-contact.png", [report/"assets/diagrams"/(stem+".png") for stem in (
    "use-case","class-catalog","class-auth","class-mvc","eer-order","nav-customer",
    "uc-003-activity","uc-017-sequence","uc-041-sequence")], (410,230))
stats={label:len(codes) for label,codes in sets.items()}
stats.update(figures=len(figures), editable_diagrams=sum("diagrams/" in f[2] for f in figures),
             numbered_tables=len(tables), docx_tables=len(word.tables),
             pdf_present=(report/"BAO_CAO_TONG_HOP.pdf").is_file(), structural_checks="PASS")
(qa/"report-structure.json").write_text(json.dumps(stats,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
print(stats)
